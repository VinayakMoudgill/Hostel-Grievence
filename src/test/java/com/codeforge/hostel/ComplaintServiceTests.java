package com.codeforge.hostel;

import com.codeforge.hostel.dto.ComplaintForm;
import com.codeforge.hostel.model.*;
import com.codeforge.hostel.repository.UserRepository;
import com.codeforge.hostel.service.ComplaintService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ComplaintServiceTests {

    @Autowired ComplaintService service;
    @Autowired UserRepository users;

    private User user(String email, Role role) {
        return users.findByEmailIgnoreCase(email).orElseThrow(() -> new AssertionError(email + " / " + role));
    }

    private Complaint newComplaint(User student) {
        ComplaintForm f = new ComplaintForm();
        f.setTitle("Fan not working");
        f.setDescription("Ceiling fan stopped");
        f.setCategory(Category.ELECTRICAL);
        f.setPriority(Priority.HIGH);
        return service.create(f, student);
    }

    @Test
    void fullLifecycle() {
        User student = user("student@hostel.com", Role.STUDENT);
        User warden = user("warden@hostel.com", Role.WARDEN);
        User staff = user("electrician@hostel.com", Role.STAFF);

        Complaint c = newComplaint(student);
        assertEquals(ComplaintStatus.OPEN, c.getStatus());
        assertEquals(student.getRoomNo(), c.getLocation(), "empty location defaults to room");

        service.assign(c.getId(), staff, warden);
        assertEquals(ComplaintStatus.IN_PROGRESS, c.getStatus());

        service.changeStatus(c.getId(), ComplaintStatus.RESOLVED, "Fixed", staff);
        assertEquals(ComplaintStatus.RESOLVED, c.getStatus());
        assertNotNull(c.getResolvedAt());

        service.changeStatus(c.getId(), ComplaintStatus.OPEN, "Still broken", student);
        assertEquals(ComplaintStatus.OPEN, c.getStatus());
        assertNull(c.getResolvedAt());

        // registered, assigned, resolved, reopened
        assertEquals(4, service.history(c).size());
    }

    @Test
    void rolesAreEnforced() {
        User student = user("student@hostel.com", Role.STUDENT);
        User other = user("shrey@hostel.com", Role.STUDENT);
        User warden = user("warden@hostel.com", Role.WARDEN);
        User staff = user("electrician@hostel.com", Role.STAFF);
        Complaint c = newComplaint(student);

        assertThrows(AccessDeniedException.class, () -> service.getForViewer(c.getId(), other));
        assertThrows(AccessDeniedException.class, () -> service.getForViewer(c.getId(), staff), "not assigned yet");
        assertThrows(AccessDeniedException.class,
                () -> service.changeStatus(c.getId(), ComplaintStatus.RESOLVED, null, student));
        assertThrows(IllegalArgumentException.class,
                () -> service.changeStatus(c.getId(), ComplaintStatus.REJECTED, "", warden), "reject needs reason");

        service.assign(c.getId(), staff, warden);
        assertThrows(AccessDeniedException.class,
                () -> service.changeStatus(c.getId(), ComplaintStatus.REJECTED, "no", staff));
    }
}
