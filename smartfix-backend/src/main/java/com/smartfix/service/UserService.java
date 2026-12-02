
package com.smartfix.service;

import java.time.LocalDateTime;
import java.util.List;
import com.smartfix.dto.LoginRequest;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import com.smartfix.dto.UpdateEmailRequest;
import com.smartfix.dto.ChangePasswordRequest;
import com.smartfix.dto.ProfileResponse;
import com.smartfix.dto.AdminUserResponse;
import com.smartfix.dto.CreateAdminRequest;
import java.util.Locale;

import com.smartfix.dto.RegisterUserRequest;
import com.smartfix.entity.Department;
import com.smartfix.entity.User;
import com.smartfix.repository.DepartmentRepository;
import com.smartfix.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            DepartmentRepository departmentRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> getAllStaff() {
        return userRepository.findByRole("STAFF");
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<AdminUserResponse> getAllUsersForAdmin() {
        return userRepository.findAll().stream()
                .map(AdminUserResponse::new)
                .toList();
    }
    
    public User loginUser(LoginRequest request) {

        // Find user using email
        User user = userRepository.findByEmailIgnoreCase(request.getEmail().trim())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid email or password"));

        // Verify credentials before revealing whether the account is inactive.
        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new IllegalArgumentException(
                    "Invalid email or password");
        }

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new IllegalArgumentException(
                    "Your account has been deactivated by the administrator. Please contact your college administrator for assistance.");
        }

        return user;
    }

    public User updateUserStatus(Integer userId, Boolean active) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found with ID: " + userId));

        user.setActive(active);

        return userRepository.save(user);
    }

    public AdminUserResponse updateUserStatusForAdmin(Integer userId, Boolean active) {
        return new AdminUserResponse(updateUserStatus(userId, active));
    }

    public User registerUser(RegisterUserRequest request) {

        // Check whether email is already registered
        String email = normalizeEmail(request.getEmail());
        if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Email is already registered");
        }

        User user = new User();

        user.setName(request.getName().trim());
        user.setEmail(email);

        // Hash password before saving
        user.setPassword(
                passwordEncoder.encode(request.getPassword()));

        user.setRole("STUDENT");
        user.setActive(true);
        user.setCreatedAt(LocalDateTime.now());

        // Set department if department ID is provided
        if (request.getDepartmentId() != null) {

            Department department = departmentRepository
                    .findById(request.getDepartmentId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Department not found"));

            user.setDepartment(department);
        }

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(Authentication authentication) {
        return new ProfileResponse(findAuthenticatedUser(authentication));
    }

    @Transactional
    public ProfileResponse updateEmail(UpdateEmailRequest request, Authentication authentication) {
        User user = findAuthenticatedUser(authentication);
        String email = normalizeEmail(request.getEmail());
        userRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (!existing.getId().equals(user.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Email is already registered");
            }
        });
        user.setEmail(email);
        return new ProfileResponse(userRepository.save(user));
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request, Authentication authentication) {
        User user = findAuthenticatedUser(authentication);
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Current password is incorrect");
        }
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Passwords do not match");
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "New password must be different from the current password");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setPasswordChangedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    @Transactional
    public ProfileResponse createAdmin(CreateAdminRequest request, Authentication authentication) {
        User admin = findAuthenticatedUser(authentication);
        requireActiveAdmin(admin);
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Passwords do not match");
        }
        String email = normalizeEmail(request.getEmail());
        if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Email is already registered");
        }

        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("ADMIN");
        user.setActive(true);
        user.setCreatedAt(LocalDateTime.now());
        return new ProfileResponse(userRepository.save(user));
    }

    private User findAuthenticatedUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Authentication is required");
        }
        User user = userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Authenticated user not found"));
        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "User account is inactive");
        }
        return user;
    }

    private void requireActiveAdmin(User user) {
        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only administrators can create administrator accounts");
        }
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
