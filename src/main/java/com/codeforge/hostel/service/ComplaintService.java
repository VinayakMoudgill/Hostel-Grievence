package com.codeforge.hostel.service;

import com.codeforge.hostel.dto.ComplaintForm;
import com.codeforge.hostel.model.*;
import com.codeforge.hostel.repository.ComplaintRepository;
import com.codeforge.hostel.repository.ComplaintUpdateRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final ComplaintUpdateRepository updateRepository;

    public ComplaintService(ComplaintRepository complaintRepository,
                            ComplaintUpdateRepository updateRepository) {
        this.complaintRepository = complaintRepository;
        this.updateRepository = updateRepository;
    }

    // ---------- Create / read ----------

    @Transactional
    public Complaint create(ComplaintForm form, User student) {
        Complaint c = new Complaint();
        c.setTitle(form.getTitle().trim());
        c.setDescription(form.getDescription().trim());
        c.setCategory(form.getCategory());
        c.setPriority(form.getPriority());
        c.setLocation(form.getLocation() == null || form.getLocation().isBlank()
                ? student.getRoomNo()
                : form.getLocation().trim());
        c.setCreatedBy(student);
        c = complaintRepository.save(c);
        updateRepository.save(new ComplaintUpdate(c, student, "Complaint registered", ComplaintStatus.OPEN));
        return c;
    }

    /** Loads a complaint and checks that {@code viewer} is allowed to see it. */
    public Complaint getForViewer(Long id, User viewer) {
        Complaint c = complaintRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Complaint #" + id + " not found"));
        if (!canView(c, viewer)) {
            throw new AccessDeniedException("You cannot view this complaint");
        }
        return c;
    }

    public boolean canView(Complaint c, User viewer) {
        return switch (viewer.getRole()) {
            case WARDEN -> true;
            case STUDENT -> c.getCreatedBy().getId().equals(viewer.getId());
            case STAFF -> c.getAssignedTo() != null && c.getAssignedTo().getId().equals(viewer.getId());
        };
    }

    public List<ComplaintUpdate> history(Complaint c) {
        return updateRepository.findByComplaintOrderByCreatedAtAsc(c);
    }

    public List<Complaint> forStudent(User student) {
        return complaintRepository.findByCreatedByOrderByCreatedAtDesc(student);
    }

    public List<Complaint> forStaff(User staff) {
        return complaintRepository.findByAssignedToOrderByCreatedAtDesc(staff);
    }

    public List<Complaint> search(ComplaintStatus status, Category category, String q) {
        return complaintRepository.search(status, category, q == null ? "" : q.trim());
    }

    // ---------- Actions ----------

    /** Warden assigns (or re-assigns) a staff member. An open complaint moves to In Progress. */
    @Transactional
    public void assign(Long id, User staff, User warden) {
        requireRole(warden, Role.WARDEN);
        if (staff.getRole() != Role.STAFF) {
            throw new IllegalArgumentException("Complaints can only be assigned to staff members");
        }
        Complaint c = getForViewer(id, warden);
        if (c.getStatus().isClosed()) {
            throw new IllegalStateException("Cannot assign a closed complaint");
        }
        c.setAssignedTo(staff);
        ComplaintStatus newStatus = null;
        if (c.getStatus() == ComplaintStatus.OPEN) {
            c.setStatus(ComplaintStatus.IN_PROGRESS);
            newStatus = ComplaintStatus.IN_PROGRESS;
        }
        complaintRepository.save(c);
        updateRepository.save(new ComplaintUpdate(c, warden, "Assigned to " + staff.getName(), newStatus));
    }

    /**
     * Changes status with an optional remark.
     * Warden: any status. Staff: only In Progress / Resolved on complaints assigned to them.
     * Student: may reopen their own resolved complaint.
     */
    @Transactional
    public void changeStatus(Long id, ComplaintStatus newStatus, String remark, User actor) {
        Complaint c = getForViewer(id, actor);
        ComplaintStatus current = c.getStatus();
        if (current == newStatus) {
            throw new IllegalStateException("Complaint is already " + newStatus.getLabel());
        }
        switch (actor.getRole()) {
            case WARDEN -> {
                if (newStatus == ComplaintStatus.REJECTED && isBlank(remark)) {
                    throw new IllegalArgumentException("Please give a reason for rejecting");
                }
            }
            case STAFF -> {
                if (newStatus != ComplaintStatus.IN_PROGRESS && newStatus != ComplaintStatus.RESOLVED) {
                    throw new AccessDeniedException("Staff can only mark In Progress or Resolved");
                }
                if (current.isClosed()) {
                    throw new IllegalStateException("Complaint is already closed");
                }
            }
            case STUDENT -> {
                if (!(current == ComplaintStatus.RESOLVED && newStatus == ComplaintStatus.OPEN)) {
                    throw new AccessDeniedException("You can only reopen a resolved complaint");
                }
                if (isBlank(remark)) {
                    throw new IllegalArgumentException("Please say why you are reopening it");
                }
            }
        }
        c.setStatus(newStatus);
        c.setResolvedAt(newStatus == ComplaintStatus.RESOLVED ? LocalDateTime.now() : null);
        complaintRepository.save(c);
        updateRepository.save(new ComplaintUpdate(c, actor, isBlank(remark) ? null : remark.trim(), newStatus));
    }

    @Transactional
    public void addComment(Long id, String message, User author) {
        if (isBlank(message)) {
            throw new IllegalArgumentException("Comment cannot be empty");
        }
        Complaint c = getForViewer(id, author);
        updateRepository.save(new ComplaintUpdate(c, author, message.trim(), null));
    }

    // ---------- Stats ----------

    public Map<ComplaintStatus, Long> countsByStatus() {
        Map<ComplaintStatus, Long> counts = new EnumMap<>(ComplaintStatus.class);
        for (ComplaintStatus s : ComplaintStatus.values()) {
            counts.put(s, complaintRepository.countByStatus(s));
        }
        return counts;
    }

    public Map<Category, Long> countsByCategory() {
        Map<Category, Long> counts = new LinkedHashMap<>();
        for (Object[] row : complaintRepository.countGroupedByCategory()) {
            counts.put((Category) row[0], (Long) row[1]);
        }
        return counts;
    }

    public long total() {
        return complaintRepository.count();
    }

    public long openCountFor(User staff) {
        return complaintRepository.countByAssignedToAndStatus(staff, ComplaintStatus.IN_PROGRESS);
    }

    private static void requireRole(User user, Role role) {
        if (user.getRole() != role) {
            throw new AccessDeniedException("Only " + role + " can do this");
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
