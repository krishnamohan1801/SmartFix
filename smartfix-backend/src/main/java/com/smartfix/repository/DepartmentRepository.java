
package com.smartfix.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartfix.entity.Department;

public interface DepartmentRepository extends JpaRepository<Department, Integer> {

}

