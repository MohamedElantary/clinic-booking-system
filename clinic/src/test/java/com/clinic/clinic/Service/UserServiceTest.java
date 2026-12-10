package com.clinic.clinic.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinic.clinic.Repository.UserRepository;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.exception.ResourceNotFoundException;
import com.clinic.clinic.model.User;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    //تأكد إنها بتحفظ المستخدم لما يكون الإيميل جديد ومش موجود قبل كده.
    void addUser_shouldSave_whenEmailIsNew() {
        User user = new User(null, "new@clinic.com", "123456", User.Role.PATIENT);
        when(userRepository.existsByEmail("new@clinic.com")).thenReturn(false);
        when(userRepository.save(user)).thenReturn(user);

        User result = userService.addUser(user);

        assertEquals("new@clinic.com", result.getEmail());
        //اتأكد إن UserService استدعى Method اسمها save() على الـ Repository، وبعتلها نفس المستخدم.
        verify(userRepository).save(user);
    }

    @Test
    //لو المستخدم حاول يسجل بإيميل موجود بالفعل، البرنامج يرمي Exception.
    // البرنامج مايحفظش المستخدم ده في قاعدة البيانات.
    void addUser_shouldThrow_whenEmailExists() {
        User user = new User(null, "dup@clinic.com", "123456", User.Role.PATIENT);
        when(userRepository.existsByEmail("dup@clinic.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> userService.addUser(user));
        verify(userRepository, never()).save(any());
    }

@Test
void findById_shouldThrow_whenNotFound() {

    when(userRepository.findById(99L))
            .thenReturn(Optional.empty());

    assertThrows(
            ResourceNotFoundException.class,
            () -> userService.findById(99L)
    );
}
    @Test
    void updateUser_shouldKeepPassword_whenNewPasswordIsBlank() {
        User existing = new User(1L, "a@clinic.com", "oldPass", User.Role.PATIENT);
        User update = new User(null, "a@clinic.com", "", User.Role.ADMIN);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.save(existing)).thenReturn(existing);

        User result = userService.updateUser(1L, update);

        assertEquals("oldPass", result.getPassword());
        assertEquals(User.Role.ADMIN, result.getRole());
    }

    @Test
    void updateUser_shouldThrow_whenNewEmailBelongsToAnotherUser() {
        User existing = new User(1L, "a@clinic.com", "pass", User.Role.PATIENT);
        User update = new User(null, "taken@clinic.com", "pass", User.Role.PATIENT);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.existsByEmail("taken@clinic.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> userService.updateUser(1L, update));
        verify(userRepository, never()).save(any());
    }
}