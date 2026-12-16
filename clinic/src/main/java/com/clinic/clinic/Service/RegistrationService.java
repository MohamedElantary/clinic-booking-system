package com.clinic.clinic.Service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinic.clinic.Repository.PatientRepository;
import com.clinic.clinic.dto.RegisterRequest;
import com.clinic.clinic.model.Patient;
import com.clinic.clinic.model.User;

@Service
public class RegistrationService {

    private final UserService userService;
    private final PatientRepository patientRepository;

    public RegistrationService(UserService userService, PatientRepository patientRepository) {
        this.userService = userService;
        this.patientRepository = patientRepository;
    }

    @Transactional
    public User registerPatient(RegisterRequest request) {

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setRole(User.Role.PATIENT);

        User savedUser = userService.addUser(user);

        Patient patient = new Patient();
        patient.setFullName(request.getFullName());
        patient.setBirthDate(request.getBirthDate());
        patient.setUser(savedUser);

        String phone = request.getPhone();
        patient.setPhone(phone == null || phone.isBlank() ? null : phone);

        patientRepository.save(patient);

        return savedUser;
    }
}