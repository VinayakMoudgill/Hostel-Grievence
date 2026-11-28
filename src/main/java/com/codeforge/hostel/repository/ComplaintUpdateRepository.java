package com.codeforge.hostel.repository;

import com.codeforge.hostel.model.Complaint;
import com.codeforge.hostel.model.ComplaintUpdate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComplaintUpdateRepository extends JpaRepository<ComplaintUpdate, Long> {

    List<ComplaintUpdate> findByComplaintOrderByCreatedAtAsc(Complaint complaint);
}
