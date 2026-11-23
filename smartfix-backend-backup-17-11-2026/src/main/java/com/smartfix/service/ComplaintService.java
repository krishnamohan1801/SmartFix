
package com.smartfix.service;
import com.smartfix.repository.DepartmentRepository;
import com.smartfix.repository.UserRepository;

import java.util.List;

import org.springframework.stereotype.Service;

import com.smartfix.entity.Complaint;
import com.smartfix.repository.ComplaintRepository;

import java.time.LocalDateTime;

import com.smartfix.dto.CreateComplaintRequest;
import com.smartfix.dto.PublicComplaintResponse;
import com.smartfix.dto.SimilarComplaintRequest;
import com.smartfix.entity.Department;
import com.smartfix.entity.User;

import java.util.Map;
import java.util.HashMap;
import com.smartfix.specification.ComplaintSpecification;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.smartfix.repository.AssignmentRepository;
import java.util.Locale;
import java.util.HashSet;
import java.util.Set;
import java.util.Arrays;
import java.util.LinkedHashMap;

@Service
public class ComplaintService 
{

    private final ComplaintRepository complaintRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final AssignmentRepository assignmentRepository;

    public ComplaintService(
            ComplaintRepository complaintRepository,
            DepartmentRepository departmentRepository,
            UserRepository userRepository,
            AssignmentRepository assignmentRepository) {

        this.complaintRepository = complaintRepository;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
        this.assignmentRepository = assignmentRepository;
    }

    
    public List<Complaint> getComplaintsByUser(Integer userId) 
    {

        return complaintRepository.findByCreatedBy_Id(userId);
    }
    
    public List<Complaint> getComplaintsByUserEmail(String email)
    {
        // 1. Find the user using their authenticated email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        ));

        // 2. Fetch complaints using the user's database ID
        return complaintRepository.findByCreatedBy_Id(user.getId());
    }
    
    public List<Complaint> getAllComplaints() 
    {
        return complaintRepository.findAll();
    }
    
    public long getTotalComplaints() 
    {
        return complaintRepository.count();
    }
    
    public long getComplaintsCountByStatus(String status) 
    {
        return complaintRepository.countByStatus(status);
    }

    public Map<String, Long> getStatusCountsByUserEmail(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
        if (!"STUDENT".equalsIgnoreCase(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only students can view student statistics");
        }

        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("TOTAL", complaintRepository.countByCreatedBy_Id(user.getId()));
        for (String status : List.of(
                "SUBMITTED", "ASSIGNED", "IN_PROGRESS", "RESOLVED", "REOPENED", "CLOSED")) {
            counts.put(status,
                    complaintRepository.countByCreatedBy_IdAndStatus(user.getId(), status));
        }
        return counts;
    }
    
    public Map<String, Long> getAllStatusCounts() 
    {

        Map<String, Long> statusCounts = new HashMap<>();

        statusCounts.put("SUBMITTED", complaintRepository.countByStatus("SUBMITTED"));
        statusCounts.put("ASSIGNED", complaintRepository.countByStatus("ASSIGNED"));
        statusCounts.put("IN_PROGRESS", complaintRepository.countByStatus("IN_PROGRESS"));
        statusCounts.put("RESOLVED", complaintRepository.countByStatus("RESOLVED"));
        statusCounts.put("REOPENED", complaintRepository.countByStatus("REOPENED"));
        statusCounts.put("CLOSED", complaintRepository.countByStatus("CLOSED"));

        return statusCounts;
    }
    
    public Map<String, Long> getAllPriorityCounts() 
    {

        Map<String, Long> priorityCounts = new HashMap<>();

        priorityCounts.put("LOW", complaintRepository.countByPriority("LOW"));
        priorityCounts.put("MEDIUM", complaintRepository.countByPriority("MEDIUM"));
        priorityCounts.put("HIGH", complaintRepository.countByPriority("HIGH"));

        return priorityCounts;
    }
    
    public Map<String, Long> getAllDepartmentCounts() 
    {

        Map<String, Long> departmentCounts = new HashMap<>();

        List<Department> departments = departmentRepository.findAll();

        for (Department department : departments) 
        {

            long count = complaintRepository
                    .findByDepartment_Id(department.getId())
                    .size();

            departmentCounts.put(department.getName(), count);
        }

        return departmentCounts;
    }
    
    public Complaint createComplaint(CreateComplaintRequest request, String email) 
    {

        // 1. Find the department selected by the user
        Department department = departmentRepository
                .findById(request.getDepartmentId())
                .orElseThrow(() ->
                        new RuntimeException("Department not found"));

     // 2. Find the logged-in user using their email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        ));

        // 3. Create a new Complaint object
        Complaint complaint = new Complaint();

        // 4. Copy details from the request
        complaint.setTitle(request.getTitle());
        complaint.setDescription(request.getDescription());
        complaint.setLocation(request.getLocation());

        // 5. Set default values
        complaint.setPriority("MEDIUM");
        complaint.setStatus("SUBMITTED");

        // 6. Associate the user and department
        complaint.setCreatedBy(user);
        complaint.setDepartment(department);

        // 7. Set timestamps
        LocalDateTime now = LocalDateTime.now();

        complaint.setCreatedAt(now);
        complaint.setUpdatedAt(now);
        complaint.setResolvedAt(null);

        // 8. Save the complaint in MySQL
        return complaintRepository.save(complaint);
    }
    
    public List<Complaint> filterComplaints(String status,String priority,Integer departmentId) 
    {
        return complaintRepository.findAll( ComplaintSpecification.filterComplaints(status,priority,departmentId ) );
    }

    public List<PublicComplaintResponse> getPublicComplaints(
            Integer departmentId, String status, String location, String search) {
        return complaintRepository.findAll().stream()
                .filter(complaint -> departmentId == null
                        || complaint.getDepartment() != null
                        && complaint.getDepartment().getId().equals(departmentId))
                .filter(complaint -> status == null || status.isBlank()
                        || status.equalsIgnoreCase(complaint.getStatus()))
                .filter(complaint -> location == null || location.isBlank()
                        || normalizeText(complaint.getLocation()).contains(normalizeText(location)))
                .filter(complaint -> search == null || search.isBlank()
                        || normalizeText((complaint.getTitle() + " " + complaint.getDescription()))
                                .contains(normalizeText(search)))
                .sorted((left, right) -> right.getCreatedAt().compareTo(left.getCreatedAt()))
                .map(this::toPublicComplaint)
                .toList();
    }

    public List<PublicComplaintResponse> findSimilarComplaints(SimilarComplaintRequest request) {
        String requestLocation = normalizeText(request.getLocation());
        String requestText = normalizeText(
                request.getTitle() + " " + (request.getDescription() == null ? "" : request.getDescription()));

        return complaintRepository.findAll().stream()
                .filter(complaint -> complaint.getDepartment() != null
                        && complaint.getDepartment().getId().equals(request.getDepartmentId()))
                .filter(complaint -> locationsSimilar(requestLocation, normalizeText(complaint.getLocation())))
                .filter(complaint -> textsSimilar(
                        requestText,
                        normalizeText(complaint.getTitle() + " " +
                                (complaint.getDescription() == null ? "" : complaint.getDescription()))))
                .sorted((left, right) -> right.getCreatedAt().compareTo(left.getCreatedAt()))
                .map(this::toPublicComplaint)
                .toList();
    }

    private PublicComplaintResponse toPublicComplaint(Complaint complaint) {
        return new PublicComplaintResponse(
                complaint.getId(),
                complaint.getTitle(),
                complaint.getDescription(),
                complaint.getLocation(),
                complaint.getStatus(),
                complaint.getDepartment() == null ? null : complaint.getDepartment().getName(),
                complaint.getCreatedAt());
    }

    private boolean locationsSimilar(String first, String second) {
        if (first.isBlank() || second.isBlank()) {
            return false;
        }
        if (first.equals(second) || first.contains(second) || second.contains(first)) {
            return true;
        }
        int threshold = Math.max(2, Math.min(first.length(), second.length()) / 5);
        return levenshteinDistance(first, second) <= threshold;
    }

    private boolean textsSimilar(String first, String second) {
        Set<String> firstTokens = meaningfulTokens(first);
        Set<String> secondTokens = meaningfulTokens(second);
        if (firstTokens.isEmpty() || secondTokens.isEmpty()) {
            return false;
        }

        Set<String> intersection = new HashSet<>(firstTokens);
        intersection.retainAll(secondTokens);
        int unionSize = firstTokens.size() + secondTokens.size() - intersection.size();
        double tokenSimilarity = unionSize == 0 ? 0 : (double) intersection.size() / unionSize;

        if (intersection.size() == 1 && intersection.iterator().next().length() < 5) {
            return false;
        }

        double titleLength = Math.min(first.length(), second.length());
        double distanceSimilarity = titleLength == 0 ? 0
                : 1.0 - ((double) levenshteinDistance(first, second) / titleLength);
        return (intersection.size() >= 2 && tokenSimilarity >= 0.24)
                || (intersection.size() >= 3 && tokenSimilarity >= 0.18)
                || distanceSimilarity >= 0.72;
    }

    private Set<String> meaningfulTokens(String text) {
        Set<String> tokens = new HashSet<>();
        Arrays.stream(text.split("[^a-z0-9]+"))
                .filter(token -> token.length() >= 3)
                .filter(token -> !Set.of(
                        "and", "the", "with", "from", "for", "not", "but", "has", "have",
                        "was", "are", "this", "that", "issue", "problem").contains(token))
                .forEach(tokens::add);
        return tokens;
    }

    private String normalizeText(String text) {
        if (text == null) {
            return "";
        }
        return text.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", " ")
                .trim()
                .replaceAll("\\s+", " ");
    }

    private int levenshteinDistance(String first, String second) {
        int[] previous = new int[second.length() + 1];
        for (int column = 0; column <= second.length(); column++) {
            previous[column] = column;
        }
        for (int row = 1; row <= first.length(); row++) {
            int[] current = new int[second.length() + 1];
            current[0] = row;
            for (int column = 1; column <= second.length(); column++) {
                int cost = first.charAt(row - 1) == second.charAt(column - 1) ? 0 : 1;
                current[column] = Math.min(
                        Math.min(current[column - 1] + 1, previous[column] + 1),
                        previous[column - 1] + cost);
            }
            previous = current;
        }
        return previous[second.length()];
    }
    
    public Complaint getComplaintById(Integer id, String email) {

        // Find the complaint
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Complaint not found with ID: " + id
                        ));

        // Find the logged-in user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        ));

        // Check whether the user is the complaint owner
        boolean isOwner = complaint.getCreatedBy().getId()
                .equals(user.getId());

        // Check whether the user is an admin
        boolean isAdmin = "ADMIN".equals(user.getRole());

     // Check whether the user is assigned staff
        boolean isAssignedStaff =
                "STAFF".equals(user.getRole()) &&
                assignmentRepository.existsByComplaint_IdAndStaff_Id(
                        complaint.getId(),
                        user.getId()
                );

        // Allow owner, admin, or assigned staff
        if (!isOwner && !isAdmin && !isAssignedStaff) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to view this complaint"
            );
        }

        return complaint;
    }
    
    public Complaint updateComplaintPriority(
            Integer complaintId,
            String priority) {

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Complaint not found with ID: " + complaintId
                        ));

        complaint.setPriority(priority);

        return complaintRepository.save(complaint);
    }
    
}
