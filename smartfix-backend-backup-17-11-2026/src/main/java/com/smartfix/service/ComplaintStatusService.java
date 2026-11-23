
package com.smartfix.service;

import java.time.LocalDateTime;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartfix.dto.UpdateComplaintStatusRequest;
import com.smartfix.entity.Complaint;
import com.smartfix.entity.ComplaintHistory;
import com.smartfix.entity.Feedback;
import com.smartfix.entity.User;
import com.smartfix.repository.ComplaintHistoryRepository;
import com.smartfix.repository.ComplaintRepository;
import com.smartfix.repository.UserRepository;
import com.smartfix.repository.AssignmentRepository;
import com.smartfix.repository.FeedbackRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ComplaintStatusService {

    private final ComplaintRepository complaintRepository;
    private final ComplaintHistoryRepository complaintHistoryRepository;
    private final UserRepository userRepository;
    private final AssignmentRepository assignmentRepository;
    private final FeedbackRepository feedbackRepository;

    public ComplaintStatusService(
            ComplaintRepository complaintRepository,
            ComplaintHistoryRepository complaintHistoryRepository,
            UserRepository userRepository,
            AssignmentRepository assignmentRepository,
            FeedbackRepository feedbackRepository) {

        this.complaintRepository = complaintRepository;
        this.complaintHistoryRepository = complaintHistoryRepository;
        this.userRepository = userRepository;
        this.assignmentRepository = assignmentRepository;
        this.feedbackRepository = feedbackRepository;
    }

    // Staff updates complaint status
    @Transactional
    public Complaint updateStatus(
            Integer complaintId,
            UpdateComplaintStatusRequest request,
            String email) {

        // 1. Find the complaint
        Complaint complaint = complaintRepository.findById(complaintId)
        		.orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Complaint not found"));

        // 2. Find logged-in staff member
        User staff = userRepository.findByEmail(email)
        		.orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Staff member not found"));

        // 3. Verify staff role and active status
        if (!Boolean.TRUE.equals(staff.getActive())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Staff member is inactive");
        }

        if (!"STAFF".equals(normalizeRole(staff.getRole()))) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only staff members can update complaint status");
        }

        // 4. Verify staff assignment
        boolean assigned = assignmentRepository
                .existsByComplaint_IdAndStaff_Id(
                        complaintId, staff.getId());

        if (!assigned) {
        	throw new ResponseStatusException(
        	        HttpStatus.FORBIDDEN,
        	        "This staff member is not assigned to this complaint"
        	);
        }

        String oldStatus = complaint.getStatus();
        String newStatus = request.getStatus().toUpperCase();

        // 5. Validate status transition
        boolean validTransition =
                ("ASSIGNED".equals(oldStatus) && "IN_PROGRESS".equals(newStatus))
                || ("REOPENED".equals(oldStatus) && "IN_PROGRESS".equals(newStatus))
                || ("IN_PROGRESS".equals(oldStatus) && "RESOLVED".equals(newStatus));

        if (!validTransition) {
            throw new IllegalArgumentException(
                    "Invalid status transition: "
                            + oldStatus + " to " + newStatus);
        }

        // 6. Update complaint
        LocalDateTime now = LocalDateTime.now();

        complaint.setStatus(newStatus);

        if ("RESOLVED".equals(newStatus)) {
            complaint.setResolvedAt(now);
        }

        complaintRepository.save(complaint);

        // 7. Create complaint history
        ComplaintHistory history = new ComplaintHistory();

        history.setComplaint(complaint);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setChangedBy(staff);
        history.setRemarks(request.getRemarks());
        history.setChangedAt(now);

        complaintHistoryRepository.save(history);

        return complaint;
    }

    // Admin closes complaint after student satisfaction confirmation
    @Transactional
    public Complaint closeComplaint(
            Integer complaintId,
            String email) 
    {

        // 1. Find the complaint
        Complaint complaint = complaintRepository.findById(complaintId)
        		.orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Complaint not found"));

        // 2. Find logged-in admin
        User admin = userRepository.findByEmail(email)
        		.orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Admin not found"));

        // 3. Verify admin role and active status
        if (!Boolean.TRUE.equals(admin.getActive())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Admin is inactive");
        }

        if (!"ADMIN".equals(normalizeRole(admin.getRole()))) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only admins can close complaints");
        }

        // 4. Complaint must be resolved
        if (!"RESOLVED".equals(complaint.getStatus())) {
            throw new IllegalArgumentException(
                    "Only resolved complaints can be closed");
        }

        // 5. Find student feedback
        Feedback feedback = feedbackRepository
                .findByComplaint_Id(complaintId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Student feedback is required before closing"));

        // 6. Verify student satisfaction
        if (!Boolean.TRUE.equals(feedback.getSatisfied())) {
            throw new IllegalArgumentException(
                    "Complaint cannot be closed because student is not satisfied");
        }

        // 7. Update complaint status
        String oldStatus = complaint.getStatus();
        LocalDateTime now = LocalDateTime.now();

        complaint.setStatus("CLOSED");

        complaintRepository.save(complaint);

        // 8. Record admin closure in complaint history
        ComplaintHistory history = new ComplaintHistory();

        history.setComplaint(complaint);
        history.setOldStatus(oldStatus);
        history.setNewStatus("CLOSED");
        history.setChangedBy(admin);
        history.setRemarks(
                "Complaint closed by admin after student confirmed satisfaction");
        history.setChangedAt(now);

        complaintHistoryRepository.save(history);

        return complaint;
    }
    
 // Admin reopens a complaint when the student is not satisfied
    @Transactional
    public Complaint reopenComplaint(Integer complaintId, String email) 
    {

        Complaint complaint = complaintRepository.findById(complaintId)
        		.orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Complaint not found"));
        User admin = userRepository.findByEmail(email)
        		.orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Admin not found"));

        if (!Boolean.TRUE.equals(admin.getActive())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Admin is inactive");
        }

        if (!"ADMIN".equals(normalizeRole(admin.getRole()))) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only admins can reopen complaints");
        }

        if (!"RESOLVED".equals(complaint.getStatus())) {
            throw new IllegalArgumentException(
                    "Only resolved complaints can be reopened");
        }

        Feedback feedback = feedbackRepository.findByComplaint_Id(complaintId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Student feedback is required before reopening"));

        if (!Boolean.FALSE.equals(feedback.getSatisfied())) {
            throw new IllegalArgumentException(
                    "Only complaints with dissatisfied feedback can be reopened");
        }

        String oldStatus = complaint.getStatus();
        LocalDateTime now = LocalDateTime.now();

        complaint.setStatus("REOPENED");
        complaint.setResolvedAt(null);

        complaintRepository.save(complaint);

        ComplaintHistory history = new ComplaintHistory();
        history.setComplaint(complaint);
        history.setOldStatus(oldStatus);
        history.setNewStatus("REOPENED");
        history.setChangedBy(admin);
        history.setRemarks(
                "Complaint reopened by admin because the student was not satisfied");
        history.setChangedAt(now);

        complaintHistoryRepository.save(history);

        return complaint;
    }

    private String normalizeRole(String role) {
        if (role == null) {
            return null;
        }

        String normalizedRole = role.trim().toUpperCase(Locale.ROOT);
        return normalizedRole.isBlank() ? null : normalizedRole;
    }
}
