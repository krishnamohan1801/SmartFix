package com.smartfix.service;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.smartfix.entity.Complaint;
import com.smartfix.entity.ComplaintHistory;
import com.smartfix.entity.User;
import com.smartfix.repository.AssignmentRepository;
import com.smartfix.repository.ComplaintRepository;
import com.smartfix.repository.ComplaintHistoryRepository;
import com.smartfix.repository.UserRepository;

@Service
public class ComplaintHistoryService {

    private static final Set<String> SUPPORTED_ROLES =
            Set.of("STUDENT", "STAFF", "ADMIN", "TEACHER");

    private final ComplaintHistoryRepository complaintHistoryRepository;
    private final ComplaintRepository complaintRepository;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;

    public ComplaintHistoryService(
            ComplaintHistoryRepository complaintHistoryRepository,
            ComplaintRepository complaintRepository,
            AssignmentRepository assignmentRepository,
            UserRepository userRepository) {
        this.complaintHistoryRepository = complaintHistoryRepository;
        this.complaintRepository = complaintRepository;
        this.assignmentRepository = assignmentRepository;
        this.userRepository = userRepository;
    }

    public List<ComplaintHistory> getComplaintHistory(
            Integer complaintId,
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User not found"));

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User account is inactive");
        }

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Complaint not found"));

        String role = normalizeRole(user.getRole());

        if (role == null || !SUPPORTED_ROLES.contains(role)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Your role is not authorized to view complaint history");
        }

        boolean isOwner = ("STUDENT".equals(role) || "TEACHER".equals(role))
                && complaint.getCreatedBy() != null
                && complaint.getCreatedBy().getId().equals(user.getId());

        boolean isAssignedStaff = "STAFF".equals(role)
                && assignmentRepository.existsByComplaint_IdAndStaff_Id(
                        complaintId,
                        user.getId());

        boolean isAdmin = "ADMIN".equals(role);

        if (!isOwner && !isAssignedStaff && !isAdmin) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to view this complaint history");
        }

        return complaintHistoryRepository
                .findByComplaint_IdOrderByChangedAtAsc(complaintId);
    }

    private String normalizeRole(String role) {
        if (role == null) {
            return null;
        }

        String normalizedRole = role.trim().toUpperCase(Locale.ROOT);
        return normalizedRole.isBlank() ? null : normalizedRole;
    }
}