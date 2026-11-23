package com.smartfix.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import com.smartfix.dto.AssignmentResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartfix.dto.AssignComplaintRequest;
import com.smartfix.entity.Assignment;
import com.smartfix.entity.Complaint;
import com.smartfix.entity.User;
import com.smartfix.repository.AssignmentRepository;
import com.smartfix.repository.ComplaintRepository;
import com.smartfix.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.smartfix.entity.ComplaintHistory;
import com.smartfix.repository.ComplaintHistoryRepository;


@Service
public class AssignmentService 
{

    private final AssignmentRepository assignmentRepository;
    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final ComplaintHistoryRepository complaintHistoryRepository;

    public AssignmentService(
            AssignmentRepository assignmentRepository,
            ComplaintRepository complaintRepository,
            UserRepository userRepository,
            ComplaintHistoryRepository complaintHistoryRepository) {

        this.assignmentRepository = assignmentRepository;
        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
        this.complaintHistoryRepository = complaintHistoryRepository;
    }
    
    public List<Complaint> getAssignedComplaints(Integer staffId) 
    {

        List<Assignment> assignments =
                assignmentRepository.findByStaff_Id(staffId);

        return assignments.stream()
                .map(Assignment::getComplaint)
                .collect(Collectors.toMap(
                        Complaint::getId,
                        complaint -> complaint,
                        (existing, duplicate) -> existing
                ))
                .values()
                .stream()
                .toList();
    }
    public List<Complaint> getAssignedComplaintsByEmail(String email)
    {
        // 1. Find the logged-in staff member using email
        User staff = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Staff member not found"
                        ));

        // 2. Verify that the user is a staff member
        if (!"STAFF".equals(staff.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only staff members can view assigned complaints"
            );
        }

        // 3. Fetch assignments belonging to this staff member
        return getAssignedComplaints(staff.getId());
    }

    public Map<String, Long> getStatusCountsByEmail(String email) {
        User staff = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Staff member not found"));

        if (!"STAFF".equalsIgnoreCase(staff.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only staff members can view staff statistics");
        }

        Map<String, Long> counts = new LinkedHashMap<>();
        for (String status : List.of(
                "SUBMITTED", "ASSIGNED", "IN_PROGRESS", "RESOLVED", "REOPENED", "CLOSED")) {
            counts.put(status, 0L);
        }
        for (Object[] row : assignmentRepository.countStatusesByStaffId(staff.getId())) {
            counts.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
        }
        counts.put("TOTAL", counts.values().stream().mapToLong(Long::longValue).sum());
        return counts;
    }
    public List<AssignmentResponse> getAllAssignments() 
    {

        List<Assignment> assignments = assignmentRepository.findAll();

        return assignments.stream()
                .map(assignment -> new AssignmentResponse(

                        assignment.getId(),

                        assignment.getComplaint().getId(),
                        assignment.getComplaint().getTitle(),
                        assignment.getComplaint().getStatus(),
                        assignment.getComplaint().getPriority(),

                        assignment.getStaff().getId(),
                        assignment.getStaff().getName(),

                        assignment.getAssignedBy().getName(),

                        assignment.getAssignedAt()

                ))
                .toList();
    }

    @Transactional
    public Assignment assignComplaint(AssignComplaintRequest request, String email) 
    {

        // 1. Find the complaint
    	Complaint complaint = complaintRepository
    	        .findById(request.getComplaintId())
    	        .orElseThrow(() ->
    	                new ResponseStatusException(
    	                        HttpStatus.NOT_FOUND,
    	                        "Complaint not found"
    	                ));

        // 2. Find the staff member
    	User staff = userRepository
    	        .findById(request.getStaffId())
    	        .orElseThrow(() ->
    	                new ResponseStatusException(
    	                        HttpStatus.NOT_FOUND,
    	                        "Staff member not found"
    	                ));
     // 3. Find the logged-in admin using email
        User admin = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Admin not found"
                        ));

        // 4. Verify that the selected user is staff
        if (!"STAFF".equals(staff.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Selected user is not a staff member"
            );
        }

        // 5. Verify that staff is active
        if (!Boolean.TRUE.equals(staff.getActive())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Staff member is inactive"
            );
        }

        // 6. Verify that the assigning user is an admin
        if (!"ADMIN".equals(admin.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only an admin can assign complaints"
            );
        }

        // 7. Verify department compatibility
        if (staff.getDepartment() == null
                || complaint.getDepartment() == null
                || !staff.getDepartment().getId()
                        .equals(complaint.getDepartment().getId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Staff member does not belong to the complaint department"
            );
        }

        // 8. Allow initial assignment or reassignment after reopening/assignment
        if (!List.of("SUBMITTED", "ASSIGNED", "REOPENED")
                .contains(complaint.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only submitted, assigned, or reopened complaints can be assigned"
            );
        }

        // 9. Create or update assignment
        Assignment assignment = assignmentRepository
                .findFirstByComplaint_Id(complaint.getId())
                .orElseGet(Assignment::new);

        assignment.setComplaint(complaint);
        assignment.setStaff(staff);
        assignment.setAssignedBy(admin);
        assignment.setAssignedAt(LocalDateTime.now());

        // 10. Update complaint status
        String oldStatus = complaint.getStatus();
        if ("SUBMITTED".equals(oldStatus)) {
            complaint.setStatus("ASSIGNED");
        }
        String newStatus = complaint.getStatus();

        // 11. Save complaint
        complaintRepository.save(complaint);

        // 12. Create complaint history
        ComplaintHistory history = new ComplaintHistory();

        history.setComplaint(complaint);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setChangedBy(admin);
        history.setRemarks(
                "SUBMITTED".equals(oldStatus)
                        ? "Complaint assigned to " + staff.getName()
                        : "Complaint reassigned to " + staff.getName());
        history.setChangedAt(LocalDateTime.now());

        // 13. Save history and assignment
        complaintHistoryRepository.save(history);

        return assignmentRepository.save(assignment);    }
}