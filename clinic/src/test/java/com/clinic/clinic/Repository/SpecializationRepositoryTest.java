package com.clinic.clinic.Repository;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import com.clinic.clinic.model.Specialization;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class SpecializationRepositoryTest {

    @Autowired
    private SpecializationRepository specializationRepository;

    @Test
    void existsByName_shouldReturnTrueOnlyWhenExists() {
        String name = "spec-" + UUID.randomUUID();
        Specialization s = new Specialization();
        s.setName(name);
        specializationRepository.save(s);

        assertTrue(specializationRepository.existsByName(name));
        assertFalse(specializationRepository.existsByName("none-" + UUID.randomUUID()));
    }
}