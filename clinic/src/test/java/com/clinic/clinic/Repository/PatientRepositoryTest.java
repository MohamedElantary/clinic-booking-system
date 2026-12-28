package com.clinic.clinic.Repository;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import com.clinic.clinic.model.Patient;
import com.clinic.clinic.model.User;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PatientRepositoryTest {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private UserRepository userRepository;

    private User saveUser(User.Role role) {
        User u = new User();
        u.setEmail("p-" + UUID.randomUUID() + "@test.com");
        u.setPassword("123456");
        u.setRole(role);
        return userRepository.save(u);
    }

    private Patient savePatient(User user) {
        Patient p = new Patient();
        p.setFullName("Test Patient");
        p.setPhone("01012345678");
        p.setBirthDate(LocalDate.of(2000, 5, 20));
        p.setUser(user);
        return patientRepository.save(p);
    }

    @Test
    void existsByUserId_shouldReturnTrueOnlyForLinkedUser() {
        User linked = saveUser(User.Role.PATIENT);
        User unlinked = saveUser(User.Role.PATIENT);
        savePatient(linked);

        assertTrue(patientRepository.existsByUserId(linked.getId()));
        assertFalse(patientRepository.existsByUserId(unlinked.getId()));
    }

    @Test
    void findByUserEmail_shouldReturnPatient() {
        User user = saveUser(User.Role.PATIENT);
        savePatient(user);

        assertTrue(patientRepository.findByUserEmail(user.getEmail()).isPresent());
        assertTrue(patientRepository.findByUserEmail("nobody@test.com").isEmpty());
    }

    @Test
    void findUsersWithoutPatient_shouldExcludeLinkedUsers() {
        User linked = saveUser(User.Role.PATIENT);
        User unlinked = saveUser(User.Role.PATIENT);
        savePatient(linked);

        List<User> result = userRepository.findUsersWithoutPatient(User.Role.PATIENT);

        assertTrue(result.stream().anyMatch(u -> u.getId().equals(unlinked.getId())));
        assertFalse(result.stream().anyMatch(u -> u.getId().equals(linked.getId())));
    }
}