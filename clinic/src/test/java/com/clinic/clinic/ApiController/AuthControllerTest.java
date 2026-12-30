package com.clinic.clinic.ApiController;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import java.util.Set;

import jakarta.validation.ConstraintViolationException;

import com.clinic.clinic.Repository.UserRepository;
import com.clinic.clinic.Service.RegistrationService;
import com.clinic.clinic.dto.RegisterRequest;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.model.User;
import com.clinic.clinic.security.CustomUserDetailsService;
import com.clinic.clinic.security.JwtService;
import com.clinic.clinic.security.SecurityConfig;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthenticationManager authenticationManager;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private RegistrationService registrationService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private static final String LOGIN_JSON = """
            {"email": "a@clinic.com", "password": "123456"}
            """;

    private static final String REGISTER_JSON = """
            {"email": "a@clinic.com", "password": "123456", "fullName": "Ahmed",
             "phone": "01012345678", "birthDate": "2000-05-20"}
            """;

    // ---------- تسجيل الدخول ----------

    @Test
    void login_shouldReturnToken_whenCredentialsAreValid() throws Exception {
        when(userRepository.findByEmail("a@clinic.com")).thenReturn(
                Optional.of(new User(1L, "a@clinic.com", "hash", User.Role.PATIENT)));
        when(jwtService.generateToken("a@clinic.com", "PATIENT")).thenReturn("fake-token");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LOGIN_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("fake-token"));

        verify(authenticationManager).authenticate(any(Authentication.class));
    }

    @Test
    void login_shouldReturn401_whenCredentialsAreWrong() throws Exception {
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("bad"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LOGIN_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Invalid email or password"));

        verify(jwtService, never()).generateToken(any(), any());
    }

    @Test
    void login_shouldReturn401_whenUserDisappearsAfterAuthentication() throws Exception {
        when(userRepository.findByEmail("a@clinic.com")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LOGIN_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void login_shouldReturn400_whenEmailIsInvalid() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "not-an-email", "password": "123456"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    // ---------- التسجيل ----------

    @Test
    void register_shouldReturn201_withPatientRole_andNoPassword() throws Exception {
        when(registrationService.registerPatient(any(RegisterRequest.class)))
                .thenReturn(new User(5L, "a@clinic.com", "hash", User.Role.PATIENT));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REGISTER_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.role").value("PATIENT"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }
        @Test
    void register_shouldReturn400_whenBirthDateIsMissing() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "a@clinic.com", "password": "123456", "fullName": "Ahmed"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.birthDate").exists());

        verify(registrationService, never()).registerPatient(any());
    }

    @Test
    void register_shouldReturn400_whenEntityValidationFailsOnSave() throws Exception {
        when(registrationService.registerPatient(any(RegisterRequest.class)))
                .thenThrow(new ConstraintViolationException("invalid", Set.of()));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REGISTER_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void register_shouldIgnoreRoleField_ifClientSendsOne() throws Exception {
        when(registrationService.registerPatient(any(RegisterRequest.class)))
                .thenReturn(new User(5L, "a@clinic.com", "hash", User.Role.PATIENT));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                                             .content("""
                                {"email": "a@clinic.com", "password": "123456", "role": "ADMIN",
                                 "fullName": "Ahmed", "birthDate": "2000-05-20"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("PATIENT"));
    }

    @Test
    void register_shouldReturn409_whenEmailExists() throws Exception {
        when(registrationService.registerPatient(any(RegisterRequest.class)))
                .thenThrow(new DuplicateResourceException("Email already exists!"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REGISTER_JSON))
                .andExpect(status().isConflict());
    }

    @Test
    void register_shouldReturn400_whenFullNameIsMissing() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "a@clinic.com", "password": "123456"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.fullName").exists());

        verify(registrationService, never()).registerPatient(any());
    }
}