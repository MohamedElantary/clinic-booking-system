package com.clinic.clinic.Service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              DoctorRepository doctorRepository,
                              PatientRepository patientRepository) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    // Get All Appointments
    @Transactional(readOnly = true)
    public List<AppointmentResponse> findAll() {
        return appointmentRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get Appointment By ID
    @Transactional(readOnly = true)
    public AppointmentResponse findById(Long id) {
        return convertToResponse(getAppointmentOrThrow(id));
    }

    // Book Appointment
    @Transactional
    public AppointmentResponse addAppointment(AppointmentRequest request) {

        if (request.getDoctorId() == null) {
            throw new InvalidRequestException("Doctor id is required");
        }
        if (request.getPatientId() == null) {
            throw new InvalidRequestException("Patient id is required");
        }
        if (request.getAppointmentTime() == null) {
            throw new InvalidRequestException("Appointment time is required");
        }

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor Not Found"));

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient Not Found"));

        validateFutureTime(request.getAppointmentTime());
        validateDoctorIsFree(doctor.getId(), request.getAppointmentTime());

        Appointment appointment = new Appointment();
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setStatus(AppointmentStatus.PENDING);

        return convertToResponse(appointmentRepository.save(appointment));
    }

    // Update Appointment 
    //PENDING الوقت بس، للمواعيد  
    @Transactional
    public AppointmentResponse updateAppointment(Long id, AppointmentRequest request) {

        Appointment appointment = getAppointmentOrThrow(id);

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

//  بس PENDING  من Confirm 
    @Transactional
    public AppointmentResponse confirmAppointment(Long id) {

        Appointment appointment = getAppointmentOrThrow(id);

        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new InvalidRequestException("Only pending appointments can be confirmed");
        }

        appointment.setStatus(AppointmentStatus.CONFIRMED);
        return convertToResponse(appointment);
    }

    //  ( PENDING أو CONFIRMED)  من  Cancel
    @Transactional
    public AppointmentResponse cancelAppointment(Long id) {

        Appointment appointment = getAppointmentOrThrow(id);

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new InvalidRequestException("Appointment is already cancelled");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        return convertToResponse(appointment);
    }

    // Delete Appointment
    @Transactional
    public void deleteAppointment(Long id) {
        appointmentRepository.delete(getAppointmentOrThrow(id));
    }

    // الوقت لازم يكون في المستقبل
    private void validateFutureTime(LocalDateTime time) {
        if (!time.isAfter(LocalDateTime.now())) {
            throw new InvalidRequestException("Appointment time must be in the future");
        }
    }

    // الدكتور مش محجوز في نفس الوقت (المواعيد الملغية مش بتتحسب)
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