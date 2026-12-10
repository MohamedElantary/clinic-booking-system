package com.clinic.clinic.Service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinic.clinic.Repository.AppointmentRepository;
import com.clinic.clinic.Repository.DoctorRepository;
import com.clinic.clinic.Repository.PatientRepository;
import com.clinic.clinic.dto.AppointmentRequest;
import com.clinic.clinic.dto.AppointmentResponse;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.exception.InvalidRequestException;
import com.clinic.clinic.exception.ResourceNotFoundException;
import com.clinic.clinic.model.Appointment;
import com.clinic.clinic.model.AppointmentStatus;
import com.clinic.clinic.model.Doctor;
import com.clinic.clinic.model.Patient;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private AppointmentService appointmentService;

    private final LocalDateTime future = LocalDateTime.now().plusDays(2);

    private Doctor doctor() {
        Doctor d = new Doctor();
        d.setId(1L);
        d.setFullName("Dr. Ali");
        return d;
    }

    private Patient patient() {
        Patient p = new Patient();
        p.setId(2L);
        p.setFullName("Ahmed");
        return p;
    }

    private AppointmentRequest request(Long doctorId, Long patientId, LocalDateTime time) {
        AppointmentRequest r = new AppointmentRequest();
        r.setDoctorId(doctorId);
        r.setPatientId(patientId);
        r.setAppointmentTime(time);
        return r;
    }

    private Appointment appointment(AppointmentStatus status, LocalDateTime time) {
        Appointment a = new Appointment();
        a.setId(5L);
        a.setDoctor(doctor());
        a.setPatient(patient());
        a.setStatus(status);
        a.setAppointmentTime(time);
        return a;
    }

    private void stubDoctorAndPatient() {
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor()));
        when(patientRepository.findById(2L)).thenReturn(Optional.of(patient()));
    }

    // ---------- الحجز ----------

    @Test
    void addAppointment_shouldSaveAsPending_whenValid() {
        stubDoctorAndPatient();
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(inv -> {
            Appointment a = inv.getArgument(0);
            a.setId(5L);
            return a;
        });

        AppointmentResponse res = appointmentService.addAppointment(request(1L, 2L, future));

        assertEquals(AppointmentStatus.PENDING, res.getStatus());
        assertEquals("Dr. Ali", res.getDoctorName());
        assertEquals("Ahmed", res.getPatientName());
        assertEquals(future, res.getAppointmentTime());
    }

    @Test
    void addAppointment_shouldThrow_whenRequiredFieldsMissing() {
        assertThrows(InvalidRequestException.class,
                () -> appointmentService.addAppointment(request(null, 2L, future)));
        assertThrows(InvalidRequestException.class,
                () -> appointmentService.addAppointment(request(1L, null, future)));
        assertThrows(InvalidRequestException.class,
                () -> appointmentService.addAppointment(request(1L, 2L, null)));
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void addAppointment_shouldThrow_whenDoctorNotFound() {
        when(doctorRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> appointmentService.addAppointment(request(1L, 2L, future)));
    }

    @Test
    void addAppointment_shouldThrow_whenPatientNotFound() {
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor()));
        when(patientRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> appointmentService.addAppointment(request(1L, 2L, future)));
    }

    @Test
    void addAppointment_shouldThrow_whenTimeIsInThePast() {
        stubDoctorAndPatient();

        assertThrows(InvalidRequestException.class,
                () -> appointmentService.addAppointment(
                        request(1L, 2L, LocalDateTime.now().minusDays(1))));
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void addAppointment_shouldThrow_whenDoctorAlreadyBooked() {
        stubDoctorAndPatient();
        when(appointmentRepository.existsByDoctorIdAndAppointmentTimeAndStatusNot(
                1L, future, AppointmentStatus.CANCELLED)).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> appointmentService.addAppointment(request(1L, 2L, future)));
        verify(appointmentRepository, never()).save(any());
    }

    // ---------- التأكيد ----------

    @Test
    void confirmAppointment_shouldConfirm_whenPending() {
        when(appointmentRepository.findById(5L))
                .thenReturn(Optional.of(appointment(AppointmentStatus.PENDING, future)));

        AppointmentResponse res = appointmentService.confirmAppointment(5L);

        assertEquals(AppointmentStatus.CONFIRMED, res.getStatus());
    }

    @ParameterizedTest
    @EnumSource(value = AppointmentStatus.class, names = {"CONFIRMED", "CANCELLED"})
    void confirmAppointment_shouldThrow_whenNotPending(AppointmentStatus status) {
        when(appointmentRepository.findById(5L))
                .thenReturn(Optional.of(appointment(status, future)));

        assertThrows(InvalidRequestException.class,
                () -> appointmentService.confirmAppointment(5L));
    }

    // ---------- الإلغاء ----------

    @ParameterizedTest
    @EnumSource(value = AppointmentStatus.class, names = {"PENDING", "CONFIRMED"})
    void cancelAppointment_shouldCancel_whenPendingOrConfirmed(AppointmentStatus status) {
        when(appointmentRepository.findById(5L))
                .thenReturn(Optional.of(appointment(status, future)));

        AppointmentResponse res = appointmentService.cancelAppointment(5L);

        assertEquals(AppointmentStatus.CANCELLED, res.getStatus());
    }

    @Test
    void cancelAppointment_shouldThrow_whenAlreadyCancelled() {
        when(appointmentRepository.findById(5L))
                .thenReturn(Optional.of(appointment(AppointmentStatus.CANCELLED, future)));

        assertThrows(InvalidRequestException.class,
                () -> appointmentService.cancelAppointment(5L));
    }

    // ---------- التعديل ----------

    @ParameterizedTest
    @EnumSource(value = AppointmentStatus.class, names = {"CONFIRMED", "CANCELLED"})
    void updateAppointment_shouldThrow_whenNotPending(AppointmentStatus status) {
        when(appointmentRepository.findById(5L))
                .thenReturn(Optional.of(appointment(status, future)));

        assertThrows(InvalidRequestException.class,
                () -> appointmentService.updateAppointment(5L, request(null, null, future.plusHours(1))));
    }

    @Test
    void updateAppointment_shouldThrow_whenTimeIsNull() {
        when(appointmentRepository.findById(5L))
                .thenReturn(Optional.of(appointment(AppointmentStatus.PENDING, future)));

        assertThrows(InvalidRequestException.class,
                () -> appointmentService.updateAppointment(5L, request(null, null, null)));
    }

    @Test
    void updateAppointment_shouldSkipChecks_whenTimeUnchanged() {
        when(appointmentRepository.findById(5L))
                .thenReturn(Optional.of(appointment(AppointmentStatus.PENDING, future)));

        AppointmentResponse res = appointmentService
                .updateAppointment(5L, request(null, null, future));

        assertEquals(future, res.getAppointmentTime());
        verify(appointmentRepository, never())
                .existsByDoctorIdAndAppointmentTimeAndStatusNot(any(), any(), any());
    }

    @Test
    void updateAppointment_shouldChangeTime_whenNewTimeIsFree() {
        LocalDateTime newTime = future.plusHours(3);
        when(appointmentRepository.findById(5L))
                .thenReturn(Optional.of(appointment(AppointmentStatus.PENDING, future)));

        AppointmentResponse res = appointmentService
                .updateAppointment(5L, request(null, null, newTime));

        assertEquals(newTime, res.getAppointmentTime());
    }

    @Test
    void updateAppointment_shouldThrow_whenNewTimeIsBusy() {
        LocalDateTime newTime = future.plusHours(3);
        when(appointmentRepository.findById(5L))
                .thenReturn(Optional.of(appointment(AppointmentStatus.PENDING, future)));
        when(appointmentRepository.existsByDoctorIdAndAppointmentTimeAndStatusNot(
                1L, newTime, AppointmentStatus.CANCELLED)).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> appointmentService.updateAppointment(5L, request(null, null, newTime)));
    }

    @Test
    void updateAppointment_shouldThrow_whenNewTimeIsInThePast() {
        when(appointmentRepository.findById(5L))
                .thenReturn(Optional.of(appointment(AppointmentStatus.PENDING, future)));

        assertThrows(InvalidRequestException.class,
                () -> appointmentService.updateAppointment(
                        5L, request(null, null, LocalDateTime.now().minusHours(1))));
    }

    // ---------- القراءة والحذف ----------

    @Test
    void findById_shouldThrow_whenNotFound() {
        when(appointmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> appointmentService.findById(99L));
    }

    @Test
    void deleteAppointment_shouldDelete_whenExists() {
        Appointment a = appointment(AppointmentStatus.PENDING, future);
        when(appointmentRepository.findById(5L)).thenReturn(Optional.of(a));

        appointmentService.deleteAppointment(5L);

        verify(appointmentRepository).delete(a);
    }

    @Test
    void deleteAppointment_shouldThrow_whenNotFound() {
        when(appointmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> appointmentService.deleteAppointment(99L));
    }
}