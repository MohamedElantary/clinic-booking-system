package com.clinic.clinic.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.clinic.clinic.Service.RegistrationService;
import com.clinic.clinic.dto.RegisterRequest;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.security.CustomUserDetailsService;
import com.clinic.clinic.security.JwtService;
import com.clinic.clinic.security.SecurityConfig;

@WebMvcTest(AuthPageController.class)
@Import(SecurityConfig.class)
@WithAnonymousUser
class AuthPageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RegistrationService registrationService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void register_shouldShowFieldError_whenBirthDateIsMissing() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("email", "a@clinic.com")
                        .param("password", "123456")
                        .param("fullName", "Ahmed"))
                .andExpect(status().isOk())
                .andExpect(view().name("register/register"))
                .andExpect(model().attributeHasFieldErrors("register", "birthDate"));

        verifyNoInteractions(registrationService);
    }

    @Test
    void register_shouldRedirectToLogin_onSuccess() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("email", "a@clinic.com")
                        .param("password", "123456")
                        .param("fullName", "Ahmed")
                        .param("birthDate", "2000-05-20"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered"));
    }

 @Test
void register_shouldShowTheError_whenTheEmailExists() throws Exception {

    when(registrationService.registerPatient(any(RegisterRequest.class)))
            .thenThrow(new DuplicateResourceException("Email already exists!"));

    mockMvc.perform(post("/register")
                    .with(csrf())
                    .param("email", "a@clinic.com")
                    .param("password", "123456")
                    .param("fullName", "Ahmed")
                    .param("birthDate", "2000-05-20"))
            .andExpect(status().isOk())
            .andExpect(view().name("register/register"))
            .andExpect(model().attribute(
                    "error", "الإيميل مستخدم بالفعل، من فضلك استخدم إيميل آخر."));
}
}