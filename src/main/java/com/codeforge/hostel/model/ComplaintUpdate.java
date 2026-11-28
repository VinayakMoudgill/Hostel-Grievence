package com.codeforge.hostel.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * One entry in a complaint's history: a status change, an assignment,
 * or just a remark/comment by a student, warden or staff member.
 */
@Entity
@Table(name = "complaint_updates")
public class ComplaintUpdate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "complaint_id")
    private Complaint complaint;

    @ManyToOne(optional = false)
    @JoinColumn(name = "author_id")
    private User author;

    @Column(length = 1000)
    private String message;

    /** Status after this update. Null if the status did not change. */
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ComplaintStatus newStatus;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public ComplaintUpdate() {
    }

    public ComplaintUpdate(Complaint complaint, User author, String message, ComplaintStatus newStatus) {
        this.complaint = complaint;
        this.author = author;
        this.message = message;
        this.newStatus = newStatus;
    }

    public Long getId() { return id; }

    public Complaint getComplaint() { return complaint; }

    public User getAuthor() { return author; }

    public String getMessage() { return message; }

    public ComplaintStatus getNewStatus() { return newStatus; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
