package com.clinic.clinic.Service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinic.clinic.Repository.DoctorRepository;
import com.clinic.clinic.Repository.PatientRepository;
import com.clinic.clinic.Repository.UserRepository;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.exception.ResourceNotFoundException;
import com.clinic.clinic.model.User;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       DoctorRepository doctorRepository,
                       PatientRepository patientRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    // Get All Users
    public List<User> findAll() {
        return userRepository.findAll();
    }

    // Get User By ID
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User Not Found"));
    }

    // Add User
    public User addUser(User user) {

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new DuplicateResourceException("Email already exists!");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    // Update User
    @Transactional
    public User updateUser(Long id, User updatedUser) {

        User existingUser = findById(id);

        boolean emailChanged = !existingUser.getEmail().equals(updatedUser.getEmail());

        if (emailChanged && userRepository.existsByEmail(updatedUser.getEmail())) {
            throw new DuplicateResourceException("Email already exists!");
        }

        existingUser.setEmail(updatedUser.getEmail());
        existingUser.setRole(updatedUser.getRole());

        if (updatedUser.getPassword() != null && !updatedUser.getPassword().isBlank()) {
            existingUser.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
        }

        return userRepository.save(existingUser);
    }

    // Delete User (ممنوع لو مربوط ببروفايل دكتور أو مريض)
    @Transactional
    public void deleteUser(Long id) {

        User user = findById(id);

        if (doctorRepository.existsByUserId(id)) {
            throw new DuplicateResourceException(
                    "Cannot delete user: linked to a doctor profile");
        }

        if (patientRepository.existsByUserId(id)) {
            throw new DuplicateResourceException(
                    "Cannot delete user: linked to a patient profile");
        }

        userRepository.delete(user);
    }
}