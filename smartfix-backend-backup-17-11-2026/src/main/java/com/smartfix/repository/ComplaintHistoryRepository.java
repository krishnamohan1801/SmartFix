
package com.smartfix.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.smartfix.entity.ComplaintHistory;
import java.util.List;


public interface ComplaintHistoryRepository
        extends JpaRepository<ComplaintHistory, Integer> {

	List<ComplaintHistory> findByComplaint_IdOrderByChangedAtAsc(Integer complaintId);
}

