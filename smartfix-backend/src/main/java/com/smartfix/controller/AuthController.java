
package com.smartfix.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.smartfix.dto.RegisterUserRequest;
import com.smartfix.dto.LoginRequest;
import com.smartfix.entity.User;
import com.smartfix.service.UserService;
import com.smartfix.security.JwtService;
import com.smartfix.dto.LoginResponse;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final UserService userService;
	private final JwtService jwtService;

	public AuthController(UserService userService, JwtService jwtService) {
	    this.userService = userService;
	    this.jwtService = jwtService;
	}

    // Registration API
    @PostMapping("/register")
    public ResponseEntity<User> registerUser(
            @Valid @RequestBody RegisterUserRequest request) {

        User registeredUser = userService.registerUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(registeredUser);
    }

    // Login API
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(
            @Valid @RequestBody LoginRequest request) {

        User loggedInUser = userService.loginUser(request);

        String token = jwtService.generateToken(loggedInUser);

        LoginResponse response = new LoginResponse(
                token,
                loggedInUser.getId(),
                loggedInUser.getName(),
                loggedInUser.getEmail(),
                loggedInUser.getRole()
        );

        return ResponseEntity.ok(response);
    }
}
