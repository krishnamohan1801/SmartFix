
package com.smartfix.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.smartfix.entity.Complaint;
import java.util.List;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;


public interface ComplaintRepository extends JpaRepository<Complaint, Integer>, JpaSpecificationExecutor<Complaint>
{
	List<Complaint> findByCreatedBy_Id(Integer userId);
	long countByStatus(String status);
	long countByPriority(String priority);
	List<Complaint> findByDepartment_Id(Integer departmentId);
	long countByCreatedBy_Id(Integer userId);
	long countByCreatedBy_IdAndStatus(Integer userId, String status);
	

}


