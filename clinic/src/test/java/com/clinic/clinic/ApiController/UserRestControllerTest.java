package com.clinic.clinic.ApiController;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.clinic.clinic.Service.UserService;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.exception.ResourceNotFoundException;
import com.clinic.clinic.model.User;
import com.clinic.clinic.security.CustomUserDetailsService;
import com.clinic.clinic.security.JwtService;
import com.clinic.clinic.security.SecurityConfig;

@org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest(UserRestController.class)
@Import(SecurityConfig.class)
@WithMockUser(roles = "ADMIN")
class UserRestControllerTest {

@Autowired
private WebApplicationContext context;

private MockMvc mockMvc;

@BeforeEach
void setUp() {
    mockMvc = MockMvcBuilders.webAppContextSetup(context)
            .apply(springSecurity())
            .build();
}

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    // ---------- العمليات الأساسية ----------

    @Test
    void findAll_shouldReturn200_withoutPassword() throws Exception {
        when(userService.findAll()).thenReturn(
                List.of(new User(1L, "a@clinic.com", "secret", User.Role.PATIENT)));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("a@clinic.com"))
                .andExpect(jsonPath("$[0].role").value("PATIENT"))
                .andExpect(jsonPath("$[0].password").doesNotExist());
    }

    @Test
    void findById_shouldReturnUser_withoutPassword() throws Exception {
        when(userService.findById(1L)).thenReturn(
                new User(1L, "a@clinic.com", "secret", User.Role.DOCTOR));

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void findById_shouldReturn404_whenNotFound() throws Exception {
        when(userService.findById(99L))
                .thenThrow(new ResourceNotFoundException("User Not Found"));

        mockMvc.perform(get("/api/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("User Not Found"));
    }

    @Test
    void addUser_shouldReturn201() throws Exception {
        when(userService.addUser(any(User.class))).thenReturn(
                new User(5L, "new@clinic.com", "hash", User.Role.PATIENT));

        String json = """
                {"email": "new@clinic.com", "password": "secret", "role": "PATIENT"}
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void addUser_shouldReturn409_whenEmailExists() throws Exception {
        when(userService.addUser(any(User.class)))
                .thenThrow(new DuplicateResourceException("Email already exists!"));

        String json = """
                {"email": "dup@clinic.com", "password": "secret", "role": "PATIENT"}
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void updateUser_shouldReturn200_whenPasswordIsOmitted() throws Exception {
        when(userService.updateUser(eq(1L), any(User.class)))
                .thenReturn(new User(1L, "a@clinic.com", "old", User.Role.ADMIN));

        String json = """
                {"email": "a@clinic.com", "role": "ADMIN"}
                """;

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }

    @Test
    void deleteUser_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());

        verify(userService).deleteUser(1L);
    }

    // ---------- التحقق من البيانات ----------

    @Test
    void addUser_shouldReturn400_whenEmailIsInvalid() throws Exception {
        String json = """
                {"email": "not-an-email", "password": "secret", "role": "PATIENT"}
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());

        verify(userService, never()).addUser(any());
    }

    @Test
    void addUser_shouldReturn400_whenPasswordIsMissing() throws Exception {
        String json = """
                {"email": "a@clinic.com", "role": "PATIENT"}
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void addUser_shouldReturn400_whenPasswordTooShort() throws Exception {
        String json = """
                {"email": "a@clinic.com", "password": "123", "role": "PATIENT"}
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void addUser_shouldReturn400_whenRoleIsMissing() throws Exception {
        String json = """
                {"email": "a@clinic.com", "password": "secret"}
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.role").exists());
    }

    @Test
    void updateUser_shouldReturn400_whenEmailIsBlank() throws Exception {
        String json = """
                {"email": "", "role": "ADMIN"}
                """;

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    // ---------- الصلاحيات ----------

    @Test
    @WithAnonymousUser
    void anonymous_shouldGet401() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userService);
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void patient_shouldGet403_onList() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }

    @Test
    @WithMockUser(roles = "DOCTOR")
    void doctor_shouldGet403_onDelete() throws Exception {
        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }

        @Test
    void deleteUser_shouldReturn409_whenUserHasProfile() throws Exception {
        doThrow(new DuplicateResourceException("Cannot delete user: linked to a doctor profile"))
                .when(userService).deleteUser(1L);

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}