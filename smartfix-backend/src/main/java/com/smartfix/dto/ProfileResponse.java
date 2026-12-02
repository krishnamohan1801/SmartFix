package com.smartfix.dto;

import com.smartfix.entity.User;

public class ProfileResponse {
    private Integer id;
    private String name;
    private String email;
    private String role;
    private Boolean active;

    public ProfileResponse(User user) {
        this.id = user.getId();
        this.name = user.getName();
        this.email = user.getEmail();
        this.role = user.getRole();
        this.active = user.getActive();
    }

    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public Boolean getActive() { return active; }
}
