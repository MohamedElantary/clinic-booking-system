package com.clinic.clinic.Repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import com.clinic.clinic.model.User;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;
 
    // Test 1: Save User
    //لما نحفظ اليوزر بيتولد اي دي تلقائي 
    @Test
    void save_shouldGenerateId() {

        User saved = userRepository.save( new User(null, "repo-test1@clinic.com", "123456", User.Role.PATIENT)  );

        assertNotNull(saved.getId());
    }

    // Test 2: Find User By Email
    @Test
    void findByEmail_shouldReturnUser() {

        userRepository.save(  new User(null, "repo-test2@clinic.com", "123456", User.Role.DOCTOR)
        );

        Optional<User> found = userRepository.findByEmail("repo-test2@clinic.com");

        assertTrue(found.isPresent());

        assertEquals(User.Role.DOCTOR, found.get().getRole());
    }

    // Test 3: Check If Email Exists
    @Test
    void existsByEmail_shouldReturnTrueOnlyWhenExists() {

        userRepository.save(
                new User(null, "repo-test3@clinic.com", "123456", User.Role.ADMIN)
        );

        assertTrue(userRepository.existsByEmail("repo-test3@clinic.com"));

        assertFalse(userRepository.existsByEmail("nobody@clinic.com"));
    }
}
