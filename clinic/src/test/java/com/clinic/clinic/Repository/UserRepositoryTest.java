package com.clinic.clinic.Repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;
import java.util.UUID;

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

private User saveUser(String email, User.Role role) {
    return userRepository.save(
        new User(null, email, "hashed-password", role)
    );
}

    private String uniqueEmail() {
        return "repo-" + UUID.randomUUID() + "@test.com";
    }

    @Test
    void save_shouldGenerateId() {
        User saved = saveUser(uniqueEmail(), User.Role.PATIENT);

        assertNotNull(saved.getId());
    }

    @Test
    void findByEmail_shouldReturnUser() {
        String email = uniqueEmail();
        saveUser(email, User.Role.DOCTOR);

        Optional<User> found = userRepository.findByEmail(email);

        assertTrue(found.isPresent());
        assertEquals(User.Role.DOCTOR, found.get().getRole());
    }

    @Test
    void findByEmail_shouldReturnEmpty_whenNotFound() {
        assertTrue(userRepository.findByEmail("nobody-" + UUID.randomUUID() + "@test.com").isEmpty());
    }

    @Test
    void existsByEmail_shouldReturnTrueOnlyWhenExists() {
        String email = uniqueEmail();
        saveUser(email, User.Role.ADMIN);

        assertTrue(userRepository.existsByEmail(email));
        assertFalse(userRepository.existsByEmail("nobody-" + UUID.randomUUID() + "@test.com"));
    }
}