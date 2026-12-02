package com.smartfix.dto;

import com.smartfix.entity.User;

public class AdminUserResponse {
    private final Integer id;
    private final String name;
    private final String email;
    private final String role;
    private final DepartmentResponse department;
    private final Boolean active;

    public AdminUserResponse(User user) {
        UserIdentityResponse identity = new UserIdentityResponse(user, true);
        this.id = identity.getId();
        this.name = identity.getName();
        this.email = identity.getEmail();
        this.role = identity.getRole();
        this.department = user.getDepartment() == null
                ? null
                : new DepartmentResponse(user.getDepartment());
        this.active = user.getActive();
    }

    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public DepartmentResponse getDepartment() { return department; }
    public Boolean getActive() { return active; }
}
