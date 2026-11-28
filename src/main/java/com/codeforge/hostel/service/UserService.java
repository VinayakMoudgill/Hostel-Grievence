package com.codeforge.hostel.service;

import com.codeforge.hostel.dto.RegisterForm;
import com.codeforge.hostel.dto.StaffForm;
import com.codeforge.hostel.model.Role;
import com.codeforge.hostel.model.User;
import com.codeforge.hostel.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean emailTaken(String email) {
        return userRepository.existsByEmailIgnoreCase(email.trim());
    }

    @Transactional
    public User registerStudent(RegisterForm form) {
        User user = new User(form.getName().trim(), form.getEmail().trim().toLowerCase(),
                passwordEncoder.encode(form.getPassword()), Role.STUDENT);
        user.setPhone(blankToNull(form.getPhone()));
        user.setHostel(form.getHostel().trim());
        user.setRoomNo(form.getRoomNo().trim());
        return userRepository.save(user);
    }

    @Transactional
    public User createStaff(StaffForm form) {
        User user = new User(form.getName().trim(), form.getEmail().trim().toLowerCase(),
                passwordEncoder.encode(form.getPassword()), Role.STAFF);
        user.setPhone(blankToNull(form.getPhone()));
        user.setSpecialization(form.getSpecialization());
        return userRepository.save(user);
    }

    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    public List<User> getAllStaff() {
        return userRepository.findByRoleOrderByNameAsc(Role.STAFF);
    }

    public long countStudents() {
        return userRepository.countByRole(Role.STUDENT);
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
