package com.clinic.clinic.Service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
import com.clinic.clinic.Repository.AppointmentRepository;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final SpecializationRepository specializationRepository;
private final AppointmentRepository appointmentRepository;


public DoctorService(
        DoctorRepository doctorRepository,
        UserRepository userRepository,
        SpecializationRepository specializationRepository,
        AppointmentRepository appointmentRepository) {

    this.doctorRepository = doctorRepository;
    this.userRepository = userRepository;
    this.specializationRepository = specializationRepository;
    this.appointmentRepository = appointmentRepository;
}

    // Get All Doctors
    @Transactional(readOnly = true)
    public List<DoctorResponse> findAll() {
        return doctorRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get Doctor By ID
    @Transactional(readOnly = true)
    public DoctorResponse findById(Long id) {
        return convertToResponse(getDoctorOrThrow(id));
    }

    // Add Doctor
    @Transactional
    public DoctorResponse addDoctor(DoctorRequest request) {

        if (request.getUserId() == null) {
            throw new InvalidRequestException("User id is required");
        }

        if (request.getSpecializationId() == null) {
            throw new InvalidRequestException("Specialization id is required");
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User Not Found"));

        if (user.getRole() != User.Role.DOCTOR) {
            throw new InvalidRequestException("User must have DOCTOR role");
        }

        if (doctorRepository.existsByUserId(user.getId())) {
            throw new DuplicateResourceException("User is already linked to another doctor");
        }

        Specialization specialization = specializationRepository
                .findById(request.getSpecializationId())
                .orElseThrow(() -> new ResourceNotFoundException("Specialization Not Found"));

        Doctor doctor = new Doctor();
        doctor.setFullName(request.getFullName());
        doctor.setPhone(request.getPhone());
        doctor.setUser(user);
        doctor.setSpecialization(specialization);

        return convertToResponse(doctorRepository.save(doctor));
    }

    // Update Doctor
    @Transactional
    public DoctorResponse updateDoctor(Long id, DoctorRequest request) {

        Doctor doctor = getDoctorOrThrow(id);

        // المستخدم ما يتغيّرش: لو اتبعت ومختلف نرفض، ولو null نتجاهله
        if (request.getUserId() != null
                && !doctor.getUser().getId().equals(request.getUserId())) {
            throw new InvalidRequestException("Cannot change the user linked to this doctor");
        }

        // التخصص بيتغيّر: لو اتبعت نتأكد إنه موجود ونحطه، ولو null نسيب الحالي
        if (request.getSpecializationId() != null) {
            Specialization specialization = specializationRepository.findById(request.getSpecializationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Specialization Not Found"));
            doctor.setSpecialization(specialization);
        }

        doctor.setFullName(request.getFullName());
        doctor.setPhone(request.getPhone());

        return convertToResponse(doctor);
    }

    // المستخدمين المتاحين للربط بدكتور جديد
    @Transactional(readOnly = true)
    public List<User> findAvailableUsers() {
        return userRepository.findUsersWithoutDoctor(User.Role.DOCTOR);
    }

    // Delete Doctor
 @Transactional
public void deleteDoctor(Long id) {

    Doctor doctor = getDoctorOrThrow(id);

    if (appointmentRepository.existsByDoctorId(doctor.getId())) {
        throw new DuplicateResourceException(
                "Cannot delete doctor because he has appointments"
        );
    }

    doctorRepository.delete(doctor);
}

    // دالة مساعدة: تجيب الدكتور أو ترمي 404
    private Doctor getDoctorOrThrow(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor Not Found"));
    }

    // دالة مساعدة: تحويل من Doctor لـ DoctorResponse
    private DoctorResponse convertToResponse(Doctor doctor) {
        return new DoctorResponse(
                doctor.getId(),
                doctor.getFullName(),
                doctor.getPhone(),
                doctor.getUser().getId(),
                doctor.getSpecialization().getId(),
                doctor.getSpecialization().getName()
        );
    }
}