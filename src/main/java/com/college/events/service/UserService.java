package com.college.events.service;

import com.college.events.dto.SignupForm;
import com.college.events.model.Role;
import com.college.events.model.User;
import com.college.events.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for creating student accounts and looking up users.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmailIgnoreCase(email.trim());
    }

    public User findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));
    }

    @Transactional
    public User registerStudent(SignupForm form) {
        String cleanEmail = form.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(cleanEmail)) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }

        User student = new User(
                form.getFullName().trim(),
                cleanEmail,
                passwordEncoder.encode(form.getPassword()),
                form.getRollNumber().trim().toUpperCase(),
                form.getDepartment().trim(),
                Role.STUDENT
        );

        return userRepository.save(student);
    }
}
