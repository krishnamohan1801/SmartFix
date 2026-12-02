package com.smartfix.dto;

import com.smartfix.entity.User;

public class UserIdentityResponse {
    private static final String MASKED_NAME = "XXXXXXXXX";
    private static final String MASKED_EMAIL = "XXXXXXXX";

    private final Integer id;
    private final String name;
    private final String email;
    private final String role;

    public UserIdentityResponse(User user, boolean maskStudentIdentity) {
        this.id = user.getId();
        boolean masked = maskStudentIdentity && "STUDENT".equalsIgnoreCase(user.getRole());
        this.name = masked ? MASKED_NAME : user.getName();
        this.email = masked ? MASKED_EMAIL : user.getEmail();
        this.role = user.getRole();
    }

    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
}
