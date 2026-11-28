package com.codeforge.hostel.repository;

import com.codeforge.hostel.model.Category;
import com.codeforge.hostel.model.Complaint;
import com.codeforge.hostel.model.ComplaintStatus;
import com.codeforge.hostel.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    List<Complaint> findByCreatedByOrderByCreatedAtDesc(User student);

    List<Complaint> findByAssignedToOrderByCreatedAtDesc(User staff);

    long countByStatus(ComplaintStatus status);

    long countByAssignedToAndStatus(User staff, ComplaintStatus status);

    /** Filter used by the warden dashboard. Null status/category or empty q means "no filter". */
    @Query("""
            select c from Complaint c
            where (:status is null or c.status = :status)
              and (:category is null or c.category = :category)
              and (:q = ''
                   or lower(c.title) like lower(concat('%', :q, '%'))
                   or lower(c.createdBy.name) like lower(concat('%', :q, '%'))
                   or lower(c.createdBy.roomNo) like lower(concat('%', :q, '%')))
            order by c.createdAt desc
            """)
    List<Complaint> search(@Param("status") ComplaintStatus status,
                           @Param("category") Category category,
                           @Param("q") String q);

    @Query("select c.category, count(c) from Complaint c group by c.category order by count(c) desc")
    List<Object[]> countGroupedByCategory();
}
