
package com.smartfix.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.smartfix.entity.Department;
import com.smartfix.repository.DepartmentRepository;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }
}

