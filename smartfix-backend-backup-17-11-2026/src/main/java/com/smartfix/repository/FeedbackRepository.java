
package com.smartfix.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.smartfix.entity.Feedback;
import java.util.Optional;

public interface FeedbackRepository extends JpaRepository<Feedback, Integer> {
	boolean existsByComplaint_Id(Integer complaintId);
	
	Optional<Feedback> findByComplaint_Id(Integer complaintId);

}

