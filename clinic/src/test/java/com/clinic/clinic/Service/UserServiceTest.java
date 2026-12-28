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
import org.springframework.security.crypto.password.PasswordEncoder;
import com.clinic.clinic.Repository.DoctorRepository;
import com.clinic.clinic.Repository.PatientRepository;

import com.clinic.clinic.Repository.UserRepository;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.exception.ResourceNotFoundException;
import com.clinic.clinic.model.User;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

        @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void addUser_shouldEncodePasswordAndSave_whenEmailIsNew() {
        User user = new User(null, "new@clinic.com", "123456", User.Role.PATIENT);
        when(userRepository.existsByEmail("new@clinic.com")).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("hashed");
        when(userRepository.save(user)).thenReturn(user);

        User result = userService.addUser(user);

        assertEquals("hashed", result.getPassword());
        verify(passwordEncoder).encode("123456");
        verify(userRepository).save(user);
    }

    @Test
    void addUser_shouldThrow_whenEmailExists() {
        User user = new User(null, "dup@clinic.com", "123456", User.Role.PATIENT);
        when(userRepository.existsByEmail("dup@clinic.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> userService.addUser(user));
        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void findById_shouldThrow_whenNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.findById(99L));
    }

    @Test
    void updateUser_shouldKeepPassword_whenNewPasswordIsBlank() {
        User existing = new User(1L, "a@clinic.com", "oldHash", User.Role.PATIENT);
        User update = new User(null, "a@clinic.com", "", User.Role.ADMIN);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.save(existing)).thenReturn(existing);

        User result = userService.updateUser(1L, update);

        assertEquals("oldHash", result.getPassword());
        assertEquals(User.Role.ADMIN, result.getRole());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void updateUser_shouldKeepPassword_whenNewPasswordIsNull() {
        User existing = new User(1L, "a@clinic.com", "oldHash", User.Role.PATIENT);
        User update = new User(null, "a@clinic.com", null, User.Role.PATIENT);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.save(existing)).thenReturn(existing);

        User result = userService.updateUser(1L, update);

        assertEquals("oldHash", result.getPassword());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void updateUser_shouldEncodeNewPassword_whenProvided() {
        User existing = new User(1L, "a@clinic.com", "oldHash", User.Role.PATIENT);
        User update = new User(null, "a@clinic.com", "newPass", User.Role.PATIENT);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(passwordEncoder.encode("newPass")).thenReturn("newHash");
        when(userRepository.save(existing)).thenReturn(existing);

        User result = userService.updateUser(1L, update);

        assertEquals("newHash", result.getPassword());
    }

    @Test
    void updateUser_shouldSkipEmailCheck_whenEmailUnchanged() {
        User existing = new User(1L, "a@clinic.com", "oldHash", User.Role.PATIENT);
        User update = new User(null, "a@clinic.com", "", User.Role.DOCTOR);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.save(existing)).thenReturn(existing);

        userService.updateUser(1L, update);

        verify(userRepository, never()).existsByEmail(any());
    }

    @Test
    void updateUser_shouldThrow_whenNewEmailBelongsToAnotherUser() {
        User existing = new User(1L, "a@clinic.com", "oldHash", User.Role.PATIENT);
        User update = new User(null, "taken@clinic.com", "", User.Role.PATIENT);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.existsByEmail("taken@clinic.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> userService.updateUser(1L, update));
        verify(userRepository, never()).save(any());
    }

    @Test
    void deleteUser_shouldDelete_whenExists() {
        User existing = new User(1L, "a@clinic.com", "hash", User.Role.PATIENT);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        userService.deleteUser(1L);

        verify(userRepository).delete(existing);
    }

    @Test
    void deleteUser_shouldThrow_whenNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.deleteUser(99L));
        verify(userRepository, never()).delete(any());
    }
        @Test
    void deleteUser_shouldThrow_whenUserHasDoctorProfile() {
        User existing = new User(1L, "a@clinic.com", "hash", User.Role.DOCTOR);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(doctorRepository.existsByUserId(1L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> userService.deleteUser(1L));
        verify(userRepository, never()).delete(any());
    }

    @Test
    void deleteUser_shouldThrow_whenUserHasPatientProfile() {
        User existing = new User(1L, "a@clinic.com", "hash", User.Role.PATIENT);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(patientRepository.existsByUserId(1L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> userService.deleteUser(1L));
        verify(userRepository, never()).delete(any());
    }
}