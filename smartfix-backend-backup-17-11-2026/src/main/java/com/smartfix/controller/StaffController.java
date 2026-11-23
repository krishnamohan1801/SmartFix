package com.smartfix.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import com.smartfix.dto.CreateStaffRequest;
import com.smartfix.dto.StaffResponse;
import com.smartfix.dto.UpdateStaffRequest;
import com.smartfix.service.StaffService;

@RestController
@RequestMapping("/api/admin/staff")
public class StaffController {

    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    @GetMapping
    public List<StaffResponse> getStaff(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer departmentId) {
        return staffService.findStaff(search, departmentId);
    }

    @PostMapping
    public ResponseEntity<StaffResponse> create(
            @Valid @RequestBody CreateStaffRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(staffService.create(request, authentication));
    }

    @PutMapping("/{id}")
    public StaffResponse update(@PathVariable Integer id, @Valid @RequestBody UpdateStaffRequest request) {
        return staffService.update(id, request);
    }

    @PatchMapping("/{id}/deactivate")
    public StaffResponse deactivate(@PathVariable Integer id, Authentication authentication) {
        return staffService.setActive(id, false, authentication);
    }

    @PatchMapping("/{id}/activate")
    public StaffResponse activate(@PathVariable Integer id, Authentication authentication) {
        return staffService.setActive(id, true, authentication);
    }
}
