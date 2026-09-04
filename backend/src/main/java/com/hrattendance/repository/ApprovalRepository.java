package com.hrattendance.repository;

import com.hrattendance.entity.Approval;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApprovalRepository extends JpaRepository<Approval, Long> {
    List<Approval> findByApprovableTypeAndApprovableId(String approvableType, Long approvableId);
}
