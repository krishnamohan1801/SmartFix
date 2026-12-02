package com.smartfix.specification;

import org.springframework.data.jpa.domain.Specification;

import com.smartfix.entity.Complaint;

public class ComplaintSpecification {

    public static Specification<Complaint> filterComplaints(
            String status,
            String priority,
            Integer departmentId) {

        return (root, query, criteriaBuilder) -> {

            var predicates = criteriaBuilder.conjunction();

            if (status != null && !status.isBlank()) {
                predicates = criteriaBuilder.and(
                        predicates,
                        criteriaBuilder.equal(root.get("status"), status)
                );
            }

            if (priority != null && !priority.isBlank()) {
                predicates = criteriaBuilder.and(
                        predicates,
                        criteriaBuilder.equal(root.get("priority"), priority)
                );
            }

            if (departmentId != null) {
                predicates = criteriaBuilder.and(
                        predicates,
                        criteriaBuilder.equal(
                                root.get("department").get("id"),
                                departmentId
                        )
                );
            }

            return predicates;
        };
    }
}
