package com.clinic.clinic.Service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinic.clinic.Repository.PatientRepository;
import com.clinic.clinic.Repository.UserRepository;
import com.clinic.clinic.dto.PatientRequest;
import com.clinic.clinic.dto.PatientResponse;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.exception.InvalidRequestException;
import com.clinic.clinic.exception.ResourceNotFoundException;
import com.clinic.clinic.model.Patient;
import com.clinic.clinic.model.User;
import com.clinic.clinic.Repository.AppointmentRepository;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;
public PatientService(
        PatientRepository patientRepository,
        UserRepository userRepository,
        AppointmentRepository appointmentRepository) {

    this.patientRepository = patientRepository;
    this.userRepository = userRepository;
    this.appointmentRepository = appointmentRepository;
}

    // Get All Patients
    public List<PatientResponse> findAll() {
        return patientRepository.findAll()    // لحد هنا هي بترجع بيشنت بس مع يوزر كامل فية باسورد 
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get Patient By ID
    public PatientResponse findById(Long id) {
        return convertToResponse(getPatientOrThrow(id));
    }

    // Add Patient
    @Transactional
    public PatientResponse addPatient(PatientRequest request) {
     // لو مفيش يوزر اي دي اتبعت 
        if (request.getUserId() == null) {
            throw new InvalidRequestException("User id is required");
        }
        // بنتحقق لو اليوزر موجود ولا لأ
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User Not Found"));

                // بنتحقق لو اليوزر ليه رول بتاعه مريض ولا لأ
        if (user.getRole() != User.Role.PATIENT) {
            throw new InvalidRequestException("User must have PATIENT role");
        }
             // بنتحقق لو اليوزر ده متربطش بمريض تاني
        if (patientRepository.existsByUserId(user.getId())) {
            throw new DuplicateResourceException("User is already linked to another patient");
        }

        Patient patient = new Patient();
        patient.setFullName(request.getFullName());
        patient.setPhone(request.getPhone());
        patient.setBirthDate(request.getBirthDate());
        patient.setUser(user);

        return convertToResponse(patientRepository.save(patient));
    }

    // Update Patient
    @Transactional
    public PatientResponse updatePatient(Long id, PatientRequest request) {

        Patient patient = getPatientOrThrow(id);

        // لو اليوزر اي دي اتغير عن اليوزر اللي موجود في المريض الحالي او كان فاضي 
        if (request.getUserId() != null && !patient.getUser().getId().equals(request.getUserId())) {
            throw new InvalidRequestException("Cannot change the user linked to this patient");
        }

        patient.setFullName(request.getFullName());
        patient.setPhone(request.getPhone());
        patient.setBirthDate(request.getBirthDate());

        return convertToResponse(patient);
    }

    // Delete Patient
 @Transactional
public void deletePatient(Long id) {

    Patient patient = getPatientOrThrow(id);

    if (appointmentRepository.existsByPatientId(patient.getId())) {
        throw new DuplicateResourceException(
                "Cannot delete patient because he has appointments"
        );
    }

    patientRepository.delete(patient);
}

    // المستخدمين المتاحين للربط بمريض جديد
public List<User> findAvailableUsers() {
    return userRepository.findUsersWithoutPatient(User.Role.PATIENT);
}



    
    // دالة مساعدة: بتجيب المريض أو ترمي 404 (بدل تكرار الكود 3 مرات)
    private Patient getPatientOrThrow(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient Not Found"));
    }

    //  PatientResponse الي patient  دالة مساعدة: تحويل من 
    // Response DTO. تحط البيانات المطلوبة منها في ال  Entity بمعنى أبسط: الدالة بتاخد بيانات المريض من 
    private PatientResponse convertToResponse(Patient patient) {
        return new PatientResponse(
                patient.getId(),
                patient.getFullName(),
                patient.getPhone(),
                patient.getBirthDate(),
                patient.getUser().getId()
        );
    }
}