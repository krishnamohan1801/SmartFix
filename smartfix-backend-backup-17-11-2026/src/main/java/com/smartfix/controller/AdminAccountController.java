package com.smartfix.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.smartfix.dto.CreateAdminRequest;
import com.smartfix.dto.ProfileResponse;
import com.smartfix.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/admins")
public class AdminAccountController {
    private final UserService userService;

    public AdminAccountController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<ProfileResponse> createAdmin(
            @Valid @RequestBody CreateAdminRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.createAdmin(request, authentication));
    }
}
