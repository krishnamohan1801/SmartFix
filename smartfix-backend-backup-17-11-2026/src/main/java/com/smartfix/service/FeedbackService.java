
package com.smartfix.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;

import com.smartfix.dto.CreateFeedbackRequest;
import com.smartfix.entity.Complaint;
import com.smartfix.entity.Feedback;
import com.smartfix.entity.User;
import com.smartfix.repository.AssignmentRepository;
import com.smartfix.repository.ComplaintRepository;
import com.smartfix.repository.FeedbackRepository;
import com.smartfix.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final AssignmentRepository assignmentRepository;

    public FeedbackService(
            FeedbackRepository feedbackRepository,
            ComplaintRepository complaintRepository,
            UserRepository userRepository,
            AssignmentRepository assignmentRepository) {

        this.feedbackRepository = feedbackRepository;
        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
        this.assignmentRepository = assignmentRepository;
    }

    @Transactional
    public Feedback submitFeedback(
            Integer complaintId,
            CreateFeedbackRequest request,
            String email) {

        // 1. Find the complaint
        Complaint complaint = complaintRepository.findById(complaintId)
        		.orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Complaint not found"));

        // 2. Find the authenticated user and verify complaint ownership
        User user = userRepository.findByEmail(email)
        		.orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        if (!complaint.getCreatedBy().getId().equals(user.getId())) {
        	throw new ResponseStatusException(
        	        HttpStatus.FORBIDDEN,
        	        "Only the original complaint filer can submit feedback");
        }

        // 3. Feedback is allowed only after resolution
        if (!"RESOLVED".equals(complaint.getStatus())) {
            throw new IllegalArgumentException(
                    "Feedback can only be submitted after complaint resolution");
        }

        // 5. Check whether feedback already exists
        Feedback feedback = feedbackRepository
                .findByComplaint_Id(complaintId)
                .orElse(null);

        if (feedback == null) {
            feedback = new Feedback();
            feedback.setComplaint(complaint);
            feedback.setUser(user);
        } else {
            if (!feedback.getUser().getId().equals(user.getId())) {
            	throw new ResponseStatusException(
            	        HttpStatus.FORBIDDEN,
            	        "You cannot update another user's feedback");
            }
            if (complaint.getResolvedAt() != null
                    && feedback.getCreatedAt() != null
                    && !feedback.getCreatedAt().isBefore(complaint.getResolvedAt())) {
                throw new IllegalArgumentException(
                        "Feedback has already been submitted for the current resolution");
            }
        }

        // 6. Set or update feedback details
        feedback.setRating(request.getRating());
        feedback.setComment(request.getComment());
        feedback.setSatisfied(request.getSatisfied());
        feedback.setCreatedAt(LocalDateTime.now());

        // 7. Save feedback
        Feedback savedFeedback = feedbackRepository.save(feedback);

        return feedbackRepository.findById(savedFeedback.getId())
        		.orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Feedback not found"));
    }

    // Secure feedback retrieval
    public Feedback getFeedbackByComplaintId(
            Integer complaintId, String email) {

        // 1. Find the complaint
        Complaint complaint = complaintRepository.findById(complaintId)
        		.orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Complaint not found"));

        // 2. Identify the requesting user
        User user = userRepository.findByEmail(email)
        		.orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        // 3. Check whether the user is the complaint owner
        boolean isOwner = complaint.getCreatedBy().getId()
                .equals(user.getId());

        // 4. Check whether the user is an admin
        boolean isAdmin = "ADMIN".equals(user.getRole());

        // 5. Check whether the user is assigned staff
        boolean isAssignedStaff =
                "STAFF".equals(user.getRole())
                && assignmentRepository.existsByComplaint_IdAndStaff_Id(
                        complaintId, user.getId());

        // 6. Deny access if none of the conditions match
        if (!isOwner && !isAdmin && !isAssignedStaff) {
            throw new AccessDeniedException(
                    "You are not authorized to view this feedback");
        }

        // 7. Return feedback
        return feedbackRepository.findByComplaint_Id(complaintId)
        		.orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Feedback not found for this complaint"));
    }
}
