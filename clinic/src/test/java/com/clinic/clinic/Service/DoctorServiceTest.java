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

import com.clinic.clinic.Repository.AppointmentRepository;
import com.clinic.clinic.Repository.DoctorRepository;
import com.clinic.clinic.Repository.SpecializationRepository;
import com.clinic.clinic.Repository.UserRepository;
import com.clinic.clinic.dto.DoctorRequest;
import com.clinic.clinic.dto.DoctorResponse;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.exception.InvalidRequestException;
import com.clinic.clinic.exception.ResourceNotFoundException;
import com.clinic.clinic.model.Doctor;
import com.clinic.clinic.model.Specialization;
import com.clinic.clinic.model.User;

@ExtendWith(MockitoExtension.class)
class DoctorServiceTest {

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SpecializationRepository specializationRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private DoctorService doctorService;

    private User user(Long id, User.Role role) {
        User u = new User();
        u.setId(id);
        u.setEmail("u" + id + "@test.com");
        u.setRole(role);
        return u;
    }

    private Specialization spec(Long id, String name) {
        Specialization s = new Specialization();
        s.setId(id);
        s.setName(name);
        return s;
    }

    private Doctor doctor(Long id, User user, Specialization spec) {
        Doctor d = new Doctor();
        d.setId(id);
        d.setFullName("Old Name");
        d.setPhone("010");
        d.setUser(user);
        d.setSpecialization(spec);
        return d;
    }

    private DoctorRequest request(Long userId, Long specId) {
        DoctorRequest r = new DoctorRequest();
        r.setFullName("Dr. Ali");
        r.setPhone("01012345678");
        r.setUserId(userId);
        r.setSpecializationId(specId);
        return r;
    }

    @Test
    void addDoctor_shouldSave_whenValid() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L, User.Role.DOCTOR)));
        when(specializationRepository.findById(5L)).thenReturn(Optional.of(spec(5L, "Cardiology")));
        when(doctorRepository.save(any(Doctor.class))).thenAnswer(inv -> {
            Doctor d = inv.getArgument(0);
            d.setId(10L);
            return d;
        });

        DoctorResponse res = doctorService.addDoctor(request(1L, 5L));

        assertEquals(10L, res.getId());
        assertEquals(5L, res.getSpecializationId());
        assertEquals("Cardiology", res.getSpecializationName());
    }

    @Test
    void addDoctor_shouldThrow_whenUserIdOrSpecializationIdMissing() {
        assertThrows(InvalidRequestException.class,
                () -> doctorService.addDoctor(request(null, 5L)));
        assertThrows(InvalidRequestException.class,
                () -> doctorService.addDoctor(request(1L, null)));
        verify(doctorRepository, never()).save(any());
    }

    @Test
    void addDoctor_shouldThrow_whenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> doctorService.addDoctor(request(1L, 5L)));
    }

    @Test
    void addDoctor_shouldThrow_whenRoleIsNotDoctor() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L, User.Role.PATIENT)));

        assertThrows(InvalidRequestException.class,
                () -> doctorService.addDoctor(request(1L, 5L)));
    }

    @Test
    void addDoctor_shouldThrow_whenUserAlreadyLinked() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L, User.Role.DOCTOR)));
        when(doctorRepository.existsByUserId(1L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> doctorService.addDoctor(request(1L, 5L)));
        verify(doctorRepository, never()).save(any());
    }

    @Test
    void addDoctor_shouldThrow_whenSpecializationNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L, User.Role.DOCTOR)));
        when(specializationRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> doctorService.addDoctor(request(1L, 5L)));
    }

    @Test
    void updateDoctor_shouldChangeSpecialization() {
        Doctor existing = doctor(7L, user(1L, User.Role.DOCTOR), spec(1L, "Cardiology"));
        when(doctorRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(specializationRepository.findById(2L)).thenReturn(Optional.of(spec(2L, "Eyes")));

        DoctorResponse res = doctorService.updateDoctor(7L, request(null, 2L));

        assertEquals(2L, res.getSpecializationId());
        assertEquals("Eyes", res.getSpecializationName());
        assertEquals("Dr. Ali", res.getFullName());
    }

    @Test
    void updateDoctor_shouldKeepSpecialization_whenIdIsNull() {
        Doctor existing = doctor(7L, user(1L, User.Role.DOCTOR), spec(1L, "Cardiology"));
        when(doctorRepository.findById(7L)).thenReturn(Optional.of(existing));

        DoctorResponse res = doctorService.updateDoctor(7L, request(null, null));

        assertEquals(1L, res.getSpecializationId());
        verify(specializationRepository, never()).findById(any());
    }

    @Test
    void updateDoctor_shouldThrow_whenTryingToChangeUser() {
        Doctor existing = doctor(7L, user(1L, User.Role.DOCTOR), spec(1L, "Cardiology"));
        when(doctorRepository.findById(7L)).thenReturn(Optional.of(existing));

        assertThrows(InvalidRequestException.class,
                () -> doctorService.updateDoctor(7L, request(2L, null)));
    }

    @Test
    void updateDoctor_shouldThrow_whenNewSpecializationNotFound() {
        Doctor existing = doctor(7L, user(1L, User.Role.DOCTOR), spec(1L, "Cardiology"));
        when(doctorRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(specializationRepository.findById(3L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> doctorService.updateDoctor(7L, request(null, 3L)));
    }

    @Test
    void findById_shouldThrow_whenNotFound() {
        when(doctorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> doctorService.findById(99L));
    }

    @Test
    void deleteDoctor_shouldDelete_whenExists() {
        Doctor existing = doctor(7L, user(1L, User.Role.DOCTOR), spec(1L, "Cardiology"));
        when(doctorRepository.findById(7L)).thenReturn(Optional.of(existing));

        doctorService.deleteDoctor(7L);

        verify(doctorRepository).delete(existing);
    }

    // 🔸 بتحتاج فحص المواعيد في deleteDoctor
    @Test
    void deleteDoctor_shouldThrow_whenHasAppointments() {
        Doctor existing = doctor(7L, user(1L, User.Role.DOCTOR), spec(1L, "Cardiology"));
        when(doctorRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(appointmentRepository.existsByDoctorId(7L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> doctorService.deleteDoctor(7L));
        verify(doctorRepository, never()).delete(any());
    }
}