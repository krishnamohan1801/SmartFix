package com.smartfix.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.smartfix.dto.ChangePasswordRequest;
import com.smartfix.dto.ProfileResponse;
import com.smartfix.dto.UpdateEmailRequest;
import com.smartfix.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ProfileResponse getProfile(Authentication authentication) {
        return userService.getProfile(authentication);
    }

    @PatchMapping("/email")
    public ProfileResponse updateEmail(
            @Valid @RequestBody UpdateEmailRequest request,
            Authentication authentication) {
        return userService.updateEmail(request, authentication);
    }

    @PatchMapping("/password")
    public ResponseEntity<?> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication) {
        userService.changePassword(request, authentication);
        return ResponseEntity.ok().body(java.util.Map.of(
                "message",
                "Password changed successfully. Please sign in again."));
    }
}
