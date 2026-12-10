package com.clinic.clinic.Service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinic.clinic.Repository.DoctorRepository;
import com.clinic.clinic.Repository.SpecializationRepository;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.exception.ResourceNotFoundException;
import com.clinic.clinic.model.Specialization;

@ExtendWith(MockitoExtension.class)
class SpecializationServiceTest {

    @Mock
    private SpecializationRepository specializationRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @InjectMocks
    private SpecializationService specializationService;

    private Specialization spec(Long id, String name) {
        Specialization s = new Specialization();
        s.setId(id);
        s.setName(name);
        return s;
    }

    @Test
    void addSpecialization_shouldSave_whenNameIsNew() {
        Specialization s = spec(null, "Cardiology");
        when(specializationRepository.existsByName("Cardiology")).thenReturn(false);
        when(specializationRepository.save(s)).thenReturn(s);

        Specialization result = specializationService.addSpecialization(s);

        assertEquals("Cardiology", result.getName());
        verify(specializationRepository).save(s);
    }

    @Test
    void addSpecialization_shouldThrow_whenNameExists() {
        Specialization s = spec(null, "Cardiology");
        when(specializationRepository.existsByName("Cardiology")).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> specializationService.addSpecialization(s));
        verify(specializationRepository, never()).save(any());
    }

    @Test
    void findById_shouldThrow_whenNotFound() {
        when(specializationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> specializationService.findById(99L));
    }

    @Test
    void updateSpecialization_shouldSucceed_whenNameUnchanged() {
        Specialization existing = spec(1L, "Cardiology");
        when(specializationRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(specializationRepository.save(existing)).thenReturn(existing);

        Specialization result = specializationService
                .updateSpecialization(1L, spec(null, "Cardiology"));

        assertEquals("Cardiology", result.getName());
        verify(specializationRepository, never()).existsByName(any());
    }

    @Test
    void updateSpecialization_shouldThrow_whenNewNameBelongsToAnother() {
        Specialization existing = spec(1L, "Cardiology");
        when(specializationRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(specializationRepository.existsByName("Eyes")).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> specializationService.updateSpecialization(1L, spec(null, "Eyes")));
        verify(specializationRepository, never()).save(any());
    }

    @Test
    void deleteSpecialization_shouldDelete_whenNoDoctors() {
        Specialization existing = spec(1L, "Cardiology");
        when(specializationRepository.findById(1L)).thenReturn(Optional.of(existing));

        specializationService.deleteSpecialization(1L);

        verify(specializationRepository).delete(existing);
    }

    // 🔸 بتحتاج فحص الأطباء في deleteSpecialization
    @Test
    void deleteSpecialization_shouldThrow_whenDoctorsAssigned() {
        Specialization existing = spec(1L, "Cardiology");
        when(specializationRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(doctorRepository.existsBySpecializationId(1L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> specializationService.deleteSpecialization(1L));
        verify(specializationRepository, never()).delete(any());
    }
}