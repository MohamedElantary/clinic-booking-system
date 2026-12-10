package com.clinic.clinic.Repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import com.clinic.clinic.model.Doctor;
import com.clinic.clinic.model.Specialization;
import com.clinic.clinic.model.User;

@DataJpaTest
@AutoConfigureTestDatabase (replace = AutoConfigureTestDatabase.Replace.NONE)
class DoctorRepositoryTest {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SpecializationRepository specializationRepository;

    private User saveUser() {
        User u = new User();
        u.setEmail("d-" + UUID.randomUUID() + "@test.com");
        u.setPassword("123456");
        u.setRole(User.Role.DOCTOR);
        return userRepository.save(u);
    }

    private Specialization saveSpec() {
        Specialization s = new Specialization();
        s.setName("spec-" + UUID.randomUUID());
        return specializationRepository.save(s);
    }

    private Doctor saveDoctor(User user, Specialization spec) {
        Doctor d = new Doctor();
        d.setFullName("Dr. Test");
        d.setPhone("01012345678");
        d.setUser(user);
        d.setSpecialization(spec);
        return doctorRepository.save(d);
    }

    @Test
    void existsByUserId_shouldReturnTrueOnlyForLinkedUser() {
        User linked = saveUser();
        User unlinked = saveUser();
        saveDoctor(linked, saveSpec());

        assertTrue(doctorRepository.existsByUserId(linked.getId()));
        assertFalse(doctorRepository.existsByUserId(unlinked.getId()));
    }

    @Test
    void existsBySpecializationId_shouldReturnTrueOnlyForUsedSpecialization() {
        Specialization used = saveSpec();
        Specialization unused = saveSpec();
        saveDoctor(saveUser(), used);

        assertTrue(doctorRepository.existsBySpecializationId(used.getId()));
        assertFalse(doctorRepository.existsBySpecializationId(unused.getId()));
    }

    @Test
    void findUsersWithoutDoctor_shouldExcludeLinkedUsers() {
        User linked = saveUser();
        User unlinked = saveUser();
        saveDoctor(linked, saveSpec());

        List<User> result = userRepository.findUsersWithoutDoctor(User.Role.DOCTOR);

        assertTrue(result.stream().anyMatch(u -> u.getId().equals(unlinked.getId())));
        assertFalse(result.stream().anyMatch(u -> u.getId().equals(linked.getId())));
    }
}