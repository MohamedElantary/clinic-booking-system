package com.clinic.clinic.Repository;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import com.clinic.clinic.model.Appointment;
import com.clinic.clinic.model.AppointmentStatus;
import com.clinic.clinic.model.Doctor;
import com.clinic.clinic.model.Patient;
import com.clinic.clinic.model.Specialization;
import com.clinic.clinic.model.User;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class AppointmentRepositoryTest {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SpecializationRepository specializationRepository;

    private User saveUser(User.Role role) {
        User u = new User();
        u.setEmail("a-" + UUID.randomUUID() + "@test.com");
        u.setPassword("123456");
        u.setRole(role);
        return userRepository.save(u);
    }

private Doctor saveDoctor() {
    Specialization s = new Specialization();
    s.setName("spec-" + UUID.randomUUID());
    specializationRepository.save(s);

    Doctor d = new Doctor();
    d.setFullName("Dr. Test");
    d.setPhone("01012345678");
    d.setUser(saveUser(User.Role.DOCTOR));
    d.setSpecialization(s);

    return doctorRepository.save(d);
}

private Patient savePatient() {
    Patient p = new Patient();
    p.setFullName("Test Patient");
    p.setPhone("01112345678");
    p.setBirthDate(LocalDate.of(2000, 1, 1));
    p.setUser(saveUser(User.Role.PATIENT));
    return patientRepository.save(p);
}

    private Appointment saveAppointment(Doctor d, Patient p, LocalDateTime time,
                                        AppointmentStatus status) {
        Appointment a = new Appointment();
        a.setDoctor(d);
        a.setPatient(p);
        a.setAppointmentTime(time);
        a.setStatus(status);
        return appointmentRepository.save(a);
    }

    @Test
    void existsByDoctorAndTimeAndStatusNot_shouldIgnoreCancelled() {
        Doctor doctor = saveDoctor();
        Patient patient = savePatient();
        LocalDateTime active = LocalDateTime.of(2030, 1, 1, 10, 0);
        LocalDateTime cancelled = LocalDateTime.of(2030, 1, 1, 11, 0);
        saveAppointment(doctor, patient, active, AppointmentStatus.PENDING);
        saveAppointment(doctor, patient, cancelled, AppointmentStatus.CANCELLED);

        assertTrue(appointmentRepository.existsByDoctorIdAndAppointmentTimeAndStatusNot(
                doctor.getId(), active, AppointmentStatus.CANCELLED));
        assertFalse(appointmentRepository.existsByDoctorIdAndAppointmentTimeAndStatusNot(
                doctor.getId(), cancelled, AppointmentStatus.CANCELLED));
    }

    @Test
    void existsByDoctorId_andExistsByPatientId_shouldWork() {
        Doctor doctor = saveDoctor();
        Patient patient = savePatient();
        Doctor otherDoctor = saveDoctor();
        Patient otherPatient = savePatient();
        saveAppointment(doctor, patient, LocalDateTime.of(2030, 1, 1, 10, 0),
                AppointmentStatus.PENDING);

        assertTrue(appointmentRepository.existsByDoctorId(doctor.getId()));
        assertTrue(appointmentRepository.existsByPatientId(patient.getId()));
        assertFalse(appointmentRepository.existsByDoctorId(otherDoctor.getId()));
        assertFalse(appointmentRepository.existsByPatientId(otherPatient.getId()));
    }

    @Test
    void findByDoctorId_shouldReturnOnlyThatDoctorsAppointments() {
        Doctor doctor = saveDoctor();
        Doctor other = saveDoctor();
        Patient patient = savePatient();
        saveAppointment(doctor, patient, LocalDateTime.of(2030, 1, 1, 10, 0),
                AppointmentStatus.PENDING);
        saveAppointment(doctor, patient, LocalDateTime.of(2030, 1, 1, 11, 0),
                AppointmentStatus.CONFIRMED);
        saveAppointment(other, patient, LocalDateTime.of(2030, 1, 1, 10, 0),
                AppointmentStatus.PENDING);

        assertEquals(2, appointmentRepository.findByDoctorId(doctor.getId()).size());
    }

    @Test
    void findByDoctorUserEmail_andFindByPatientUserEmail_shouldFilterByOwner() {
        Doctor doctor = saveDoctor();
        Patient patient = savePatient();
        Doctor otherDoctor = saveDoctor();
        Patient otherPatient = savePatient();
        saveAppointment(doctor, patient, LocalDateTime.of(2030, 1, 1, 10, 0),
                AppointmentStatus.PENDING);
        saveAppointment(otherDoctor, otherPatient, LocalDateTime.of(2030, 1, 1, 10, 0),
                AppointmentStatus.PENDING);

        assertEquals(1, appointmentRepository
                .findByDoctorUserEmail(doctor.getUser().getEmail()).size());
        assertEquals(1, appointmentRepository
                .findByPatientUserEmail(patient.getUser().getEmail()).size());
        assertTrue(appointmentRepository.findByPatientUserEmail("nobody@test.com").isEmpty());
    }
}