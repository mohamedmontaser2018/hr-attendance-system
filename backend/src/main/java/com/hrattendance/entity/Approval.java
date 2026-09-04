package com.hrattendance.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Append-only approval decision log (parallel to AuditLog: no status/version
 * of its own; a leave/overtime request's current status lives on that
 * request row itself, this table is purely the immutable decision trail).
 */
@Getter
@Setter
@Entity
@Table(name = "approvals")
public class Approval {

    public static final String TYPE_LEAVE_REQUEST = "LEAVE_REQUEST";
    public static final String TYPE_OVERTIME_REQUEST = "OVERTIME_REQUEST";
    public static final String DECISION_APPROVED = "APPROVED";
    public static final String DECISION_REJECTED = "REJECTED";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "approvable_type", nullable = false, length = 30)
    private String approvableType;

    @Column(name = "approvable_id", nullable = false)
    private Long approvableId;

    @ManyToOne
    @JoinColumn(name = "approver_user_id", nullable = false)
    private User approverUser;

    @Column(nullable = false, length = 30)
    private String decision;

    @Column(length = 1000)
    private String comment;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
