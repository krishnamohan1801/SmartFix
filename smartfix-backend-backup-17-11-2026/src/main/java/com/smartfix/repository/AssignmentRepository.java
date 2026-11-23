
package com.smartfix.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.smartfix.entity.Assignment;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface AssignmentRepository extends JpaRepository<Assignment, Integer> 
{
	boolean existsByComplaint_Id(Integer complaintId);
	
	boolean existsByComplaint_IdAndStaff_Id(
	        Integer complaintId, Integer staffId);
	
	List<Assignment> findByStaff_Id(Integer staffId);
	
	Optional<Assignment> findFirstByComplaint_Id(Integer complaintId);
	List<Assignment> findByComplaint_Id(Integer complaintId);

	@Query("""
		select c.status, count(distinct c.id)
		from Assignment a join a.complaint c
		where a.staff.id = :staffId
		group by c.status
	""")
	List<Object[]> countStatusesByStaffId(@Param("staffId") Integer staffId);
}

