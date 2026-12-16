package com.clinic.clinic.Service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public AppointmentService(AppointmentRepository appointmentRepository, DoctorRepository doctorRepository,  PatientRepository patientRepository) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    // المدير يشوف الكل، والدكتور مواعيده، والمريض مواعيده
    @Transactional(readOnly = true)
    public List<AppointmentResponse> findAll(Authentication auth) {

        List<Appointment> appointments;

        if (hasRole(auth, "ROLE_ADMIN")) {
            appointments = appointmentRepository.findAll();
        } else if (hasRole(auth, "ROLE_DOCTOR")) {
            appointments = appointmentRepository.findByDoctorUserEmail(auth.getName());
        } else {
            appointments = appointmentRepository.findByPatientUserEmail(auth.getName());
        }

        return appointments.stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AppointmentResponse findById(Long id, Authentication auth) {
        Appointment appointment = getAppointmentOrThrow(id);
        checkAccess(appointment, auth);
        return convertToResponse(appointment);
    }

    // الحجز: المريض باسمه من التوكن، والمدير يحدد patientId
    @Transactional
    public AppointmentResponse addAppointment(AppointmentRequest request, Authentication auth) {

        if (request.getDoctorId() == null) {
            throw new InvalidRequestException("Doctor id is required");
        }
        if (request.getAppointmentTime() == null) {
            throw new InvalidRequestException("Appointment time is required");
        }

        Patient patient = resolvePatient(request, auth);

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor Not Found"));

        validateFutureTime(request.getAppointmentTime());
        validateDoctorIsFree(doctor.getId(), request.getAppointmentTime());

        Appointment appointment = new Appointment();
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setStatus(AppointmentStatus.PENDING);

        return convertToResponse(appointmentRepository.save(appointment));
    }

    @Transactional
    public AppointmentResponse updateAppointment(Long id, AppointmentRequest request,
                                                 Authentication auth) {

        Appointment appointment = getAppointmentOrThrow(id);
        checkAccess(appointment, auth);

        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new InvalidRequestException("Only pending appointments can be updated");
        }

        if (request.getAppointmentTime() == null) {
            throw new InvalidRequestException("Appointment time is required");
        }

        boolean timeChanged = !appointment.getAppointmentTime().equals(request.getAppointmentTime());

        if (timeChanged) {
            validateFutureTime(request.getAppointmentTime());
            validateDoctorIsFree(appointment.getDoctor().getId(), request.getAppointmentTime());
            appointment.setAppointmentTime(request.getAppointmentTime());
        }

        return convertToResponse(appointment);
    }

    @Transactional
    public AppointmentResponse confirmAppointment(Long id, Authentication auth) {

        Appointment appointment = getAppointmentOrThrow(id);
        checkAccess(appointment, auth);

        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new InvalidRequestException("Only pending appointments can be confirmed");
        }

        appointment.setStatus(AppointmentStatus.CONFIRMED);
        return convertToResponse(appointment);
    }

    @Transactional
    public AppointmentResponse cancelAppointment(Long id, Authentication auth) {

        Appointment appointment = getAppointmentOrThrow(id);
        checkAccess(appointment, auth);

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new InvalidRequestException("Appointment is already cancelled");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        return convertToResponse(appointment);
    }

    // الحذف للمدير بس (متحكم فيه من SecurityConfig)
    @Transactional
    public void deleteAppointment(Long id) {
        appointmentRepository.delete(getAppointmentOrThrow(id));
    }

    // ---------- دوال مساعدة ----------

    private Patient resolvePatient(AppointmentRequest request, Authentication auth) {

        if (hasRole(auth, "ROLE_PATIENT")) {
            return patientRepository.findByUserEmail(auth.getName())
                    .orElseThrow(() -> new InvalidRequestException(
                            "No patient profile is linked to your account"));
        }

        if (request.getPatientId() == null) {
            throw new InvalidRequestException("Patient id is required");
        }

        return patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient Not Found"));
    }

    private boolean hasRole(Authentication auth, String role) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(role));
    }

    // المدير يعدّي، والباقي لازم يكون دكتور الموعد أو مريضه
    private void checkAccess(Appointment appointment, Authentication auth) {

        if (hasRole(auth, "ROLE_ADMIN")) {
            return;
        }

        String email = auth.getName();

        boolean isDoctorOfAppointment =
                appointment.getDoctor().getUser().getEmail().equals(email);
        boolean isPatientOfAppointment =
                appointment.getPatient().getUser().getEmail().equals(email);

        if (!isDoctorOfAppointment && !isPatientOfAppointment) {
            throw new AccessForbiddenException("You are not allowed to access this appointment");
        }
    }

    private void validateFutureTime(LocalDateTime time) {
        if (!time.isAfter(LocalDateTime.now())) {
            throw new InvalidRequestException("Appointment time must be in the future");
        }
    }

    private void validateDoctorIsFree(Long doctorId, LocalDateTime time) {
        if (appointmentRepository.existsByDoctorIdAndAppointmentTimeAndStatusNot(
                doctorId, time, AppointmentStatus.CANCELLED)) {
            throw new DuplicateResourceException("Doctor is already booked at this time");
        }
    }

    private Appointment getAppointmentOrThrow(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment Not Found"));
    }

    private AppointmentResponse convertToResponse(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getAppointmentTime(),
                appointment.getStatus(),
                appointment.getDoctor().getId(),
                appointment.getDoctor().getFullName(),
                appointment.getPatient().getId(),
                appointment.getPatient().getFullName()
        );
    }
}