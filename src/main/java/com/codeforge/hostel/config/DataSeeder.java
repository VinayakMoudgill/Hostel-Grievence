package com.codeforge.hostel.config;

import com.codeforge.hostel.model.*;
import com.codeforge.hostel.repository.ComplaintRepository;
import com.codeforge.hostel.repository.ComplaintUpdateRepository;
import com.codeforge.hostel.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Creates demo accounts and a few complaints the first time the app runs on an empty DB. */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository users;
    private final ComplaintRepository complaints;
    private final ComplaintUpdateRepository updates;
    private final PasswordEncoder encoder;

    public DataSeeder(UserRepository users, ComplaintRepository complaints,
                      ComplaintUpdateRepository updates, PasswordEncoder encoder) {
        this.users = users;
        this.complaints = complaints;
        this.updates = updates;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (users.count() > 0) {
            return;
        }

        User warden = users.save(new User("Hostel Warden", "warden@hostel.com", encoder.encode("warden123"), Role.WARDEN));

        User electrician = staff("Ramesh Kumar", "electrician@hostel.com", Category.ELECTRICAL);
        User plumber = staff("Suresh Singh", "plumber@hostel.com", Category.PLUMBING);
        staff("Anil Sharma", "network@hostel.com", Category.INTERNET);

        User vinayak = student("Vinayak Moudgil", "student@hostel.com", "Hostel J", "J-214");
        User shrey = student("Shrey Kumra", "shrey@hostel.com", "Hostel J", "J-118");

        Complaint c1 = complaint(vinayak, "Tube light not working", "The tube light in my room stopped working two days ago.",
                Category.ELECTRICAL, Priority.MEDIUM, "J-214");
        Complaint c2 = complaint(shrey, "Leaking tap in washroom", "The tap in the 1st floor washroom keeps leaking water all night.",
                Category.PLUMBING, Priority.HIGH, "1st floor washroom");
        complaint(vinayak, "Wi-Fi very slow in evening", "Internet speed drops below 1 Mbps every evening after 8 PM.",
                Category.INTERNET, Priority.LOW, "J-214");

        c1.setAssignedTo(electrician);
        c1.setStatus(ComplaintStatus.IN_PROGRESS);
        complaints.save(c1);
        updates.save(new ComplaintUpdate(c1, warden, "Assigned to " + electrician.getName(), ComplaintStatus.IN_PROGRESS));

        c2.setAssignedTo(plumber);
        c2.setStatus(ComplaintStatus.RESOLVED);
        c2.setResolvedAt(java.time.LocalDateTime.now());
        complaints.save(c2);
        updates.save(new ComplaintUpdate(c2, warden, "Assigned to " + plumber.getName(), ComplaintStatus.IN_PROGRESS));
        updates.save(new ComplaintUpdate(c2, plumber, "Replaced the washer, tap fixed.", ComplaintStatus.RESOLVED));

        log.info("Demo data created. Logins: warden@hostel.com/warden123, electrician@hostel.com/staff123, student@hostel.com/student123");
    }

    private User staff(String name, String email, Category area) {
        User u = new User(name, email, encoder.encode("staff123"), Role.STAFF);
        u.setSpecialization(area);
        return users.save(u);
    }

    private User student(String name, String email, String hostel, String room) {
        User u = new User(name, email, encoder.encode("student123"), Role.STUDENT);
        u.setHostel(hostel);
        u.setRoomNo(room);
        return users.save(u);
    }

    private Complaint complaint(User by, String title, String desc, Category cat, Priority p, String location) {
        Complaint c = new Complaint();
        c.setTitle(title);
        c.setDescription(desc);
        c.setCategory(cat);
        c.setPriority(p);
        c.setLocation(location);
        c.setCreatedBy(by);
        c = complaints.save(c);
        updates.save(new ComplaintUpdate(c, by, "Complaint registered", ComplaintStatus.OPEN));
        return c;
    }
}
