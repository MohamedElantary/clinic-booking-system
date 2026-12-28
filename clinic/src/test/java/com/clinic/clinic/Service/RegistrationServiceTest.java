package com.clinic.clinic.Service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinic.clinic.Repository.PatientRepository;
import com.clinic.clinic.dto.RegisterRequest;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.model.Patient;
import com.clinic.clinic.model.User;    

@ExtendWith(MockitoExtension.class)
class RegistrationServiceTest {

    @Mock
    private UserService userService;

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private RegistrationService registrationService;

    private RegisterRequest request(String phone) {
        RegisterRequest r = new RegisterRequest();
        r.setEmail("new@clinic.com");
        r.setPassword("123456");
        r.setFullName("Ahmed");
        r.setPhone(phone);
        r.setBirthDate(LocalDate.of(2000, 5, 20));
        return r;
    }

    private void stubAddUser() {
        when(userService.addUser(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(7L);
            return u;
        });
    }

    @Test
    void registerPatient_shouldCreateUserAsPatient_andLinkedPatientProfile() {
        stubAddUser();

        User result = registrationService.registerPatient(request("01012345678"));

        assertEquals(7L, result.getId());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userService).addUser(userCaptor.capture());
        assertEquals(User.Role.PATIENT, userCaptor.getValue().getRole());
        assertEquals("new@clinic.com", userCaptor.getValue().getEmail());
        assertEquals("123456", userCaptor.getValue().getPassword());

        ArgumentCaptor<Patient> patientCaptor = ArgumentCaptor.forClass(Patient.class);
        verify(patientRepository).save(patientCaptor.capture());
        Patient patient = patientCaptor.getValue();
        assertEquals("Ahmed", patient.getFullName());
        assertEquals("01012345678", patient.getPhone());
        assertEquals(LocalDate.of(2000, 5, 20), patient.getBirthDate());
        assertEquals(7L, patient.getUser().getId());
    }

    @Test
    void registerPatient_shouldStoreNullPhone_whenPhoneIsBlank() {
        stubAddUser();

        registrationService.registerPatient(request("  "));

        ArgumentCaptor<Patient> patientCaptor = ArgumentCaptor.forClass(Patient.class);
        verify(patientRepository).save(patientCaptor.capture());
        assertNull(patientCaptor.getValue().getPhone());
    }

    @Test
    void registerPatient_shouldNotCreatePatient_whenEmailExists() {
        when(userService.addUser(any(User.class)))
                .thenThrow(new DuplicateResourceException("Email already exists!"));

        assertThrows(DuplicateResourceException.class,
                () -> registrationService.registerPatient(request("01012345678")));
        verify(patientRepository, never()).save(any());
    }
}