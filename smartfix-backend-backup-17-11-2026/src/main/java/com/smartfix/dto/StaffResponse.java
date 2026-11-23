package com.smartfix.dto;

import com.smartfix.entity.User;

public class StaffResponse {

    private Integer id;
    private String name;
    private String email;
    private String role;
    private Integer departmentId;
    private String departmentName;
    private Boolean active;

    public StaffResponse(User user) {
        this.id = user.getId();
        this.name = user.getName();
        this.email = user.getEmail();
        this.role = user.getRole();
        this.active = user.getActive();
        if (user.getDepartment() != null) {
            this.departmentId = user.getDepartment().getId();
            this.departmentName = user.getDepartment().getName();
        }
    }

    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public Integer getDepartmentId() { return departmentId; }
    public String getDepartmentName() { return departmentName; }
    public Boolean getActive() { return active; }
}
