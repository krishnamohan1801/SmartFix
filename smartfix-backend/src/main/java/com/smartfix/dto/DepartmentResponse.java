package com.smartfix.dto;

import com.smartfix.entity.Department;

public class DepartmentResponse {
    private final Integer id;
    private final String name;

    public DepartmentResponse(Department department) {
        this.id = department.getId();
        this.name = department.getName();
    }

    public Integer getId() { return id; }
    public String getName() { return name; }
}
