package com.clinic.clinic.Service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.clinic.clinic.Repository.AppointmentRepository;
import com.clinic.clinic.Repository.DoctorRepository;
import com.clinic.clinic.Repository.PatientRepository;
import com.clinic.clinic.dto.AppointmentRequest;
import com.clinic.clinic.dto.AppointmentResponse;
import com.clinic.clinic.exception.AccessForbiddenException;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.exception.InvalidRequestException;
import com.clinic.clinic.exception.ResourceNotFoundException;
import com.clinic.clinic.model.Appointment;
import com.clinic.clinic.model.AppointmentStatus;
import com.clinic.clinic.model.Doctor;
import com.clinic.clinic.model.Patient;
import com.clinic.clinic.model.User;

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

    private static final String DOCTOR_EMAIL = "doc@test.com";
    private static final String PATIENT_EMAIL = "pat@test.com";

    private final LocalDateTime future = LocalDateTime.now().plusDays(2);

    // ---------- أدوات مساعدة ----------

    private Authentication auth(String email, String role) {
        return new UsernamePasswordAuthenticationToken(
                email, null, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
    }

    private Authentication patientAuth() {
        return auth(PATIENT_EMAIL, "PATIENT");
    }

    private Authentication doctorAuth() {
        return auth(DOCTOR_EMAIL, "DOCTOR");
    }

    private Authentication adminAuth() {
        return auth("admin@test.com", "ADMIN");
    }

    private User user(String email) {
        User u = new User();
        u.setEmail(email);
        return u;
    }

    private Doctor doctor() {
        Doctor d = new Doctor();
        d.setId(1L);
        d.setFullName("Dr. Ali");
        d.setUser(user(DOCTOR_EMAIL));
        return d;
    }

    private Patient patient() {
        Patient p = new Patient();
        p.setId(2L);
        p.setFullName("Ahmed");
        p.setUser(user(PATIENT_EMAIL));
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

    private void stubFindAppointment(AppointmentStatus status) {
        when(appointmentRepository.findById(5L))
                .thenReturn(Optional.of(appointment(status, future)));
    }

    private void stubSaveAssignsId() {
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(inv -> {
            Appointment a = inv.getArgument(0);
            a.setId(5L);
            return a;
        });
    }

    // ---------- عرض المواعيد حسب الدور ----------

    @Test
    void findAll_asAdmin_shouldReturnEverything() {
        when(appointmentRepository.findAll())
                .thenReturn(List.of(appointment(AppointmentStatus.PENDING, future)));

        List<AppointmentResponse> result = appointmentService.findAll(adminAuth());

        assertEquals(1, result.size());
        verify(appointmentRepository, never()).findByDoctorUserEmail(any());
        verify(appointmentRepository, never()).findByPatientUserEmail(any());
    }

    @Test
    void findAll_asDoctor_shouldReturnOwnAppointmentsOnly() {
        when(appointmentRepository.findByDoctorUserEmail(DOCTOR_EMAIL))
                .thenReturn(List.of(appointment(AppointmentStatus.PENDING, future)));

        List<AppointmentResponse> result = appointmentService.findAll(doctorAuth());

        assertEquals(1, result.size());
        verify(appointmentRepository, never()).findAll();
        verify(appointmentRepository, never()).findByPatientUserEmail(any());
    }

    @Test
    void findAll_asPatient_shouldReturnOwnAppointmentsOnly() {
        when(appointmentRepository.findByPatientUserEmail(PATIENT_EMAIL))
                .thenReturn(List.of(appointment(AppointmentStatus.PENDING, future)));

        List<AppointmentResponse> result = appointmentService.findAll(patientAuth());

        assertEquals(1, result.size());
        assertEquals("Ahmed", result.get(0).getPatientName());
        verify(appointmentRepository, never()).findAll();
        verify(appointmentRepository, never()).findByDoctorUserEmail(any());
    }

    // ---------- عرض موعد واحد ----------

    @Test
    void findById_shouldThrow_whenNotFound() {
        when(appointmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> appointmentService.findById(99L, adminAuth()));
    }

    @Test
    void findById_shouldAllowOwnerPatientOwnerDoctorAndAdmin() {
        stubFindAppointment(AppointmentStatus.PENDING);

        assertEquals(5L, appointmentService.findById(5L, patientAuth()).getId());
        assertEquals(5L, appointmentService.findById(5L, doctorAuth()).getId());
        assertEquals(5L, appointmentService.findById(5L, adminAuth()).getId());
    }

    @Test
    void findById_shouldThrowForbidden_forAnotherPatient() {
        stubFindAppointment(AppointmentStatus.PENDING);

        assertThrows(AccessForbiddenException.class,
                () -> appointmentService.findById(5L, auth("other@test.com", "PATIENT")));
    }

    @Test
    void findById_shouldThrowForbidden_forAnotherDoctor() {
        stubFindAppointment(AppointmentStatus.PENDING);

        assertThrows(AccessForbiddenException.class,
                () -> appointmentService.findById(5L, auth("other-doc@test.com", "DOCTOR")));
    }

    // ---------- الحجز ----------

    @Test
    void addAppointment_asPatient_shouldUseOwnProfile_andIgnoreRequestedPatientId() {
        when(patientRepository.findByUserEmail(PATIENT_EMAIL)).thenReturn(Optional.of(patient()));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor()));
        stubSaveAssignsId();

        AppointmentResponse res = appointmentService
                .addAppointment(request(1L, 99L, future), patientAuth());

        assertEquals(2L, res.getPatientId());
        assertEquals("Ahmed", res.getPatientName());
        assertEquals("Dr. Ali", res.getDoctorName());
        assertEquals(AppointmentStatus.PENDING, res.getStatus());
        verify(patientRepository, never()).findById(any());
    }

    @Test
    void addAppointment_asPatient_shouldThrow_whenNoPatientProfile() {
        when(patientRepository.findByUserEmail(PATIENT_EMAIL)).thenReturn(Optional.empty());

        assertThrows(InvalidRequestException.class,
                () -> appointmentService.addAppointment(request(1L, null, future), patientAuth()));
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void addAppointment_asAdmin_shouldBookForTheGivenPatient() {
        when(patientRepository.findById(2L)).thenReturn(Optional.of(patient()));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor()));
        stubSaveAssignsId();

        AppointmentResponse res = appointmentService
                .addAppointment(request(1L, 2L, future), adminAuth());

        assertEquals(2L, res.getPatientId());
        assertEquals(AppointmentStatus.PENDING, res.getStatus());
    }

    @Test
    void addAppointment_asAdmin_shouldThrow_whenPatientIdMissing() {
        assertThrows(InvalidRequestException.class,
                () -> appointmentService.addAppointment(request(1L, null, future), adminAuth()));
    }

    @Test
    void addAppointment_asAdmin_shouldThrow_whenPatientNotFound() {
        when(patientRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> appointmentService.addAppointment(request(1L, 2L, future), adminAuth()));
    }

    @Test
    void addAppointment_shouldThrow_whenDoctorIdOrTimeMissing() {
        assertThrows(InvalidRequestException.class,
                () -> appointmentService.addAppointment(request(null, null, future), patientAuth()));
        assertThrows(InvalidRequestException.class,
                () -> appointmentService.addAppointment(request(1L, null, null), patientAuth()));
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void addAppointment_shouldThrow_whenDoctorNotFound() {
        when(patientRepository.findByUserEmail(PATIENT_EMAIL)).thenReturn(Optional.of(patient()));
        when(doctorRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> appointmentService.addAppointment(request(1L, null, future), patientAuth()));
    }

    @Test
    void addAppointment_shouldThrow_whenTimeIsInThePast() {
        when(patientRepository.findByUserEmail(PATIENT_EMAIL)).thenReturn(Optional.of(patient()));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor()));

        assertThrows(InvalidRequestException.class,
                () -> appointmentService.addAppointment(
                        request(1L, null, LocalDateTime.now().minusDays(1)), patientAuth()));
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void addAppointment_shouldThrow_whenDoctorAlreadyBooked() {
        when(patientRepository.findByUserEmail(PATIENT_EMAIL)).thenReturn(Optional.of(patient()));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor()));
        when(appointmentRepository.existsByDoctorIdAndAppointmentTimeAndStatusNot(
                1L, future, AppointmentStatus.CANCELLED)).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> appointmentService.addAppointment(request(1L, null, future), patientAuth()));
        verify(appointmentRepository, never()).save(any());
    }

    // ---------- التأكيد ----------

    @Test
    void confirmAppointment_shouldConfirm_whenOwnerDoctorAndPending() {
        stubFindAppointment(AppointmentStatus.PENDING);

        AppointmentResponse res = appointmentService.confirmAppointment(5L, doctorAuth());

        assertEquals(AppointmentStatus.CONFIRMED, res.getStatus());
    }

    @Test
    void confirmAppointment_shouldAllowAdmin() {
        stubFindAppointment(AppointmentStatus.PENDING);

        AppointmentResponse res = appointmentService.confirmAppointment(5L, adminAuth());

        assertEquals(AppointmentStatus.CONFIRMED, res.getStatus());
    }

    @Test
    void confirmAppointment_shouldThrowForbidden_forAnotherDoctor() {
        stubFindAppointment(AppointmentStatus.PENDING);

        assertThrows(AccessForbiddenException.class,
                () -> appointmentService.confirmAppointment(5L, auth("other-doc@test.com", "DOCTOR")));
    }

    @ParameterizedTest
    @EnumSource(value = AppointmentStatus.class, names = {"CONFIRMED", "CANCELLED"})
    void confirmAppointment_shouldThrow_whenNotPending(AppointmentStatus status) {
        stubFindAppointment(status);

        assertThrows(InvalidRequestException.class,
                () -> appointmentService.confirmAppointment(5L, doctorAuth()));
    }

    // ---------- الإلغاء ----------

    @ParameterizedTest
    @EnumSource(value = AppointmentStatus.class, names = {"PENDING", "CONFIRMED"})
    void cancelAppointment_shouldCancel_whenOwnerPatient(AppointmentStatus status) {
        stubFindAppointment(status);

        AppointmentResponse res = appointmentService.cancelAppointment(5L, patientAuth());

        assertEquals(AppointmentStatus.CANCELLED, res.getStatus());
    }

    @Test
    void cancelAppointment_shouldAllowOwnerDoctor() {
        stubFindAppointment(AppointmentStatus.PENDING);

        AppointmentResponse res = appointmentService.cancelAppointment(5L, doctorAuth());

        assertEquals(AppointmentStatus.CANCELLED, res.getStatus());
    }

    @Test
    void cancelAppointment_shouldThrowForbidden_forAnotherPatient() {
        stubFindAppointment(AppointmentStatus.PENDING);

        assertThrows(AccessForbiddenException.class,
                () -> appointmentService.cancelAppointment(5L, auth("other@test.com", "PATIENT")));
    }

    @Test
    void cancelAppointment_shouldThrow_whenAlreadyCancelled() {
        stubFindAppointment(AppointmentStatus.CANCELLED);

        assertThrows(InvalidRequestException.class,
                () -> appointmentService.cancelAppointment(5L, patientAuth()));
    }

    // ---------- التعديل ----------

    @Test
    void updateAppointment_shouldChangeTime_whenNewTimeIsFree() {
        LocalDateTime newTime = future.plusHours(3);
        stubFindAppointment(AppointmentStatus.PENDING);

        AppointmentResponse res = appointmentService
                .updateAppointment(5L, request(null, null, newTime), patientAuth());

        assertEquals(newTime, res.getAppointmentTime());
    }

    @Test
    void updateAppointment_shouldSkipChecks_whenTimeUnchanged() {
        stubFindAppointment(AppointmentStatus.PENDING);

        AppointmentResponse res = appointmentService
                .updateAppointment(5L, request(null, null, future), patientAuth());

        assertEquals(future, res.getAppointmentTime());
        verify(appointmentRepository, never())
                .existsByDoctorIdAndAppointmentTimeAndStatusNot(any(), any(), any());
    }

    @Test
    void updateAppointment_shouldThrowForbidden_forAnotherPatient() {
        stubFindAppointment(AppointmentStatus.PENDING);

        assertThrows(AccessForbiddenException.class,
                () -> appointmentService.updateAppointment(
                        5L, request(null, null, future.plusHours(1)),
                        auth("other@test.com", "PATIENT")));
    }

    @ParameterizedTest
    @EnumSource(value = AppointmentStatus.class, names = {"CONFIRMED", "CANCELLED"})
    void updateAppointment_shouldThrow_whenNotPending(AppointmentStatus status) {
        stubFindAppointment(status);

        assertThrows(InvalidRequestException.class,
                () -> appointmentService.updateAppointment(
                        5L, request(null, null, future.plusHours(1)), patientAuth()));
    }

    @Test
    void updateAppointment_shouldThrow_whenTimeIsNull() {
        stubFindAppointment(AppointmentStatus.PENDING);

        assertThrows(InvalidRequestException.class,
                () -> appointmentService.updateAppointment(
                        5L, request(null, null, null), patientAuth()));
    }

    @Test
    void updateAppointment_shouldThrow_whenNewTimeIsBusy() {
        LocalDateTime newTime = future.plusHours(3);
        stubFindAppointment(AppointmentStatus.PENDING);
        when(appointmentRepository.existsByDoctorIdAndAppointmentTimeAndStatusNot(
                1L, newTime, AppointmentStatus.CANCELLED)).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> appointmentService.updateAppointment(
                        5L, request(null, null, newTime), patientAuth()));
    }

    @Test
    void updateAppointment_shouldThrow_whenNewTimeIsInThePast() {
        stubFindAppointment(AppointmentStatus.PENDING);

        assertThrows(InvalidRequestException.class,
                () -> appointmentService.updateAppointment(
                        5L, request(null, null, LocalDateTime.now().minusHours(1)), patientAuth()));
    }

    // ---------- الحذف ----------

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
        verify(appointmentRepository, never()).delete(any());
    }
}