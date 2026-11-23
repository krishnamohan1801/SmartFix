package com.smartfix.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.smartfix.entity.PasswordResetToken;
import com.smartfix.entity.User;
import com.smartfix.repository.PasswordResetTokenRepository;
import com.smartfix.repository.UserRepository;

@Service
public class PasswordResetService {

    private static final String GENERIC_MESSAGE =
            "If an account exists with this email, password reset instructions will be sent.";
    private static final Duration REQUEST_INTERVAL = Duration.ofMinutes(1);

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final SecureRandom secureRandom = new SecureRandom();
    private final ConcurrentMap<String, Long> lastRequests = new ConcurrentHashMap<>();
    private final String frontendBaseUrl;
    private final String senderEmail;
    private final int expiryMinutes;

    public PasswordResetService(UserRepository userRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            ObjectProvider<JavaMailSender> mailSenderProvider,
            @Value("${app.frontend.base-url}") String frontendBaseUrl,
            @Value("${app.mail.from:}") String senderEmail,
            @Value("${app.password-reset.expiry-minutes:15}") int expiryMinutes) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSenderProvider = mailSenderProvider;
        this.frontendBaseUrl = frontendBaseUrl;
        this.senderEmail = senderEmail;
        this.expiryMinutes = expiryMinutes;
    }

    @Transactional
    public void requestReset(String email, String clientKey) {
        enforceRateLimit(clientKey);
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null || senderEmail.isBlank() || frontendBaseUrl.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Password reset email service is not configured");
        }

        User user = userRepository.findByEmailIgnoreCase(email.trim()).orElse(null);
        if (user == null || !Boolean.TRUE.equals(user.getActive())) {
            return;
        }

        tokenRepository.deleteByUser_Id(user.getId());
        String rawToken = generateToken();
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUser(user);
        resetToken.setTokenHash(hash(rawToken));
        resetToken.setExpiresAt(LocalDateTime.now().plusMinutes(expiryMinutes));
        tokenRepository.save(resetToken);

        String resetUrl = frontendBaseUrl.replaceAll("/+$", "") + "/reset-password.html?token="
                + java.net.URLEncoder.encode(rawToken, StandardCharsets.UTF_8);
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderEmail);
        message.setTo(user.getEmail());
        message.setSubject("SmartFix password reset");
        message.setText("Use this link within " + expiryMinutes
                + " minutes to reset your SmartFix password:\n\n" + resetUrl
                + "\n\nIf you did not request this, you can ignore this email.");
        try {
            mailSender.send(message);
        } catch (MailException ex) {
            tokenRepository.deleteByUser_Id(user.getId());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Password reset email could not be sent");
        }
    }

    @Transactional
    public void resetPassword(String rawToken, String newPassword, String confirmPassword) {
        if (!newPassword.equals(confirmPassword)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match");
        }
        if (!newPassword.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Password must be at least 8 characters and include upper, lower, and numeric characters");
        }

        PasswordResetToken resetToken = tokenRepository.findByTokenHash(hash(rawToken))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Reset token is invalid or expired"));
        if (resetToken.getUsedAt() != null
                || resetToken.getExpiresAt().isBefore(LocalDateTime.now())
                || !Boolean.TRUE.equals(resetToken.getUser().getActive())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Reset token is invalid or expired");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        resetToken.setUsedAt(LocalDateTime.now());
        userRepository.save(user);
        tokenRepository.save(resetToken);
    }

    public String genericMessage() {
        return GENERIC_MESSAGE;
    }

    private void enforceRateLimit(String clientKey) {
        long now = System.currentTimeMillis();
        String key = clientKey == null || clientKey.isBlank() ? "unknown" : clientKey;
        Long previous = lastRequests.putIfAbsent(key, now);
        if (previous != null && now - previous < REQUEST_INTERVAL.toMillis()) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Please wait before requesting another password reset");
        }
        if (previous != null) {
            lastRequests.put(key, now);
        }
    }

    private String generateToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is unavailable", ex);
        }
    }
}
