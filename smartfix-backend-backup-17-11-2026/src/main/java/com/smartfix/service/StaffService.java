package com.smartfix.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.smartfix.dto.CreateStaffRequest;
import com.smartfix.dto.StaffResponse;
import com.smartfix.dto.UpdateStaffRequest;
import com.smartfix.entity.Department;
import com.smartfix.entity.User;
import com.smartfix.repository.DepartmentRepository;
import com.smartfix.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class StaffService {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;

    public StaffService(UserRepository userRepository, DepartmentRepository departmentRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<StaffResponse> findStaff(String search, Integer departmentId) {
        String normalizedSearch = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        return userRepository.findByRole("STAFF").stream()
                .filter(user -> normalizedSearch.isBlank()
                        || user.getName().toLowerCase(Locale.ROOT).contains(normalizedSearch)
                        || user.getEmail().toLowerCase(Locale.ROOT).contains(normalizedSearch))
                .filter(user -> departmentId == null
                        || user.getDepartment() != null && departmentId.equals(user.getDepartment().getId()))
                .map(StaffResponse::new)
                .collect(Collectors.toList());
    }

    @Transactional
    public StaffResponse create(CreateStaffRequest request, Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication is required");
        }
        User admin = userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Authenticated user not found"));
        if (!Boolean.TRUE.equals(admin.getActive())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "User account is inactive");
        }
        if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only administrators can create staff accounts");
        }
        validateMatchingPasswords(request.getPassword(), request.getConfirmPassword());
        String email = normalizeEmail(request.getEmail());
        ensureEmailAvailable(email, null);
        Department department = findDepartment(request.getDepartmentId());

        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("STAFF");
        user.setDepartment(department);
        user.setActive(true);
        user.setCreatedAt(LocalDateTime.now());
        return new StaffResponse(userRepository.save(user));
    }

    @Transactional
    public StaffResponse update(Integer id, UpdateStaffRequest request) {
        User user = findStaff(id);
        String email = normalizeEmail(request.getEmail());
        ensureEmailAvailable(email, id);
        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setDepartment(findDepartment(request.getDepartmentId()));
        return new StaffResponse(userRepository.save(user));
    }

    @Transactional
    public StaffResponse setActive(Integer id, boolean active, Authentication authentication) {
        User user = findStaff(id);
        if (!active && authentication != null && user.getEmail().equalsIgnoreCase(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The currently logged-in admin cannot deactivate themselves");
        }
        user.setActive(active);
        return new StaffResponse(userRepository.save(user));
    }

    private User findStaff(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Staff member not found"));
        if (!"STAFF".equalsIgnoreCase(user.getRole())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User is not a staff member");
        }
        return user;
    }

    private Department findDepartment(Integer id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Department not found"));
        if (!Boolean.TRUE.equals(department.getActive())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Department is inactive");
        }
        return department;
    }

    private void ensureEmailAvailable(String email, Integer currentId) {
        userRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (currentId == null || !currentId.equals(existing.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
            }
        });
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private void validateMatchingPasswords(String password, String confirmPassword) {
        if (!password.equals(confirmPassword)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match");
        }
    }
}
