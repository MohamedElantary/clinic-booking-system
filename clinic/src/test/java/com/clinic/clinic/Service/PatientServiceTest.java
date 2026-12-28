package com.clinic.clinic.Service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinic.clinic.Repository.AppointmentRepository;
import com.clinic.clinic.Repository.PatientRepository;
import com.clinic.clinic.Repository.UserRepository;
import com.clinic.clinic.dto.PatientRequest;
import com.clinic.clinic.dto.PatientResponse;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.exception.InvalidRequestException;
import com.clinic.clinic.exception.ResourceNotFoundException;
import com.clinic.clinic.model.Patient;
import com.clinic.clinic.model.User;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private PatientService patientService;

    private User user(Long id, User.Role role) {
        User u = new User();
        u.setId(id);
        u.setEmail("u" + id + "@test.com");
        u.setRole(role);
        return u;
    }

    private Patient patient(Long id, User user) {
        Patient p = new Patient();
        p.setId(id);
        p.setFullName("Old Name");
        p.setPhone("010");
        p.setBirthDate(LocalDate.of(1990, 1, 1));
        p.setUser(user);
        return p;
    }

    private PatientRequest request(Long userId) {
        PatientRequest r = new PatientRequest();
        r.setFullName("Ahmed");
        r.setPhone("01012345678");
        r.setBirthDate(LocalDate.of(2000, 5, 20));
        r.setUserId(userId);
        return r;
    }

    @Test
    void addPatient_shouldSave_whenValid() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L, User.Role.PATIENT)));
        when(patientRepository.save(any(Patient.class))).thenAnswer(inv -> {
            Patient p = inv.getArgument(0);
            p.setId(10L);
            return p;
        });

        PatientResponse res = patientService.addPatient(request(1L));

        assertEquals(10L, res.getId());
        assertEquals(1L, res.getUserId());
        assertEquals("Ahmed", res.getFullName());
    }

    @Test
    void addPatient_shouldThrow_whenUserIdIsNull() {
        assertThrows(InvalidRequestException.class,
                () -> patientService.addPatient(request(null)));
        verify(patientRepository, never()).save(any());
    }

    @Test
    void addPatient_shouldThrow_whenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> patientService.addPatient(request(1L)));
    }

    @Test
    void addPatient_shouldThrow_whenRoleIsNotPatient() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L, User.Role.DOCTOR)));

        assertThrows(InvalidRequestException.class,
                () -> patientService.addPatient(request(1L)));
        verify(patientRepository, never()).save(any());
    }

    @Test
    void addPatient_shouldThrow_whenUserAlreadyLinked() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L, User.Role.PATIENT)));
        when(patientRepository.existsByUserId(1L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> patientService.addPatient(request(1L)));
        verify(patientRepository, never()).save(any());
    }

    @Test
    void updatePatient_shouldUpdateFields_whenUserIdIsNull() {
        Patient existing = patient(5L, user(1L, User.Role.PATIENT));
        when(patientRepository.findById(5L)).thenReturn(Optional.of(existing));

        PatientResponse res = patientService.updatePatient(5L, request(null));

        assertEquals("Ahmed", res.getFullName());
        assertEquals("01012345678", res.getPhone());
        assertEquals(1L, res.getUserId());
    }

    @Test
    void updatePatient_shouldThrow_whenTryingToChangeUser() {
        Patient existing = patient(5L, user(1L, User.Role.PATIENT));
        when(patientRepository.findById(5L)).thenReturn(Optional.of(existing));

        assertThrows(InvalidRequestException.class,
                () -> patientService.updatePatient(5L, request(2L)));
    }

    @Test
    void findById_shouldThrow_whenNotFound() {
        when(patientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> patientService.findById(99L));
    }

    @Test
    void deletePatient_shouldDelete_whenExists() {
        Patient existing = patient(5L, user(1L, User.Role.PATIENT));
        when(patientRepository.findById(5L)).thenReturn(Optional.of(existing));

        patientService.deletePatient(5L);

        verify(patientRepository).delete(existing);
    }

    @Test
    void deletePatient_shouldThrow_whenNotFound() {
        when(patientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> patientService.deletePatient(99L));
        verify(patientRepository, never()).delete(any());
    }

    // 🔸 بتحتاج فحص المواعيد في deletePatient
    @Test
    void deletePatient_shouldThrow_whenHasAppointments() {
        Patient existing = patient(5L, user(1L, User.Role.PATIENT));
        when(patientRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(appointmentRepository.existsByPatientId(5L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> patientService.deletePatient(5L));
        verify(patientRepository, never()).delete(any());
    }
}   