package com.smartfix.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.smartfix.entity.PasswordResetToken;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Integer> {
    Optional<PasswordResetToken> findByTokenHash(String tokenHash);
    void deleteByUser_Id(Integer userId);
}
