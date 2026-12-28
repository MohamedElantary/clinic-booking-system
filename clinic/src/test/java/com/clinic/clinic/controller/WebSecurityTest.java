
package com.clinic.clinic.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.clinic.clinic.Service.RegistrationService;
import com.clinic.clinic.Service.UserService;
import com.clinic.clinic.security.CustomUserDetailsService;
import com.clinic.clinic.security.JwtService;
import com.clinic.clinic.security.SecurityConfig;

@WebMvcTest({UserController.class, AuthPageController.class})
@Import(SecurityConfig.class)
class WebSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private RegistrationService registrationService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void anonymous_shouldBeRedirectedToLogin() throws Exception {

        mockMvc.perform(get("/users"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        verifyNoInteractions(userService);
    }

    @Test
    void loginPage_shouldBePublic() throws Exception {

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login/login"));
    }

    @Test
    void registerPage_shouldBePublic() throws Exception {

        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("register/register"));
    }

    @Test
    void patient_shouldGet403_onAdminPages() throws Exception {

        mockMvc.perform(get("/users")
                        .with(user("patient").roles("PATIENT")))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }

    @Test
    void doctor_shouldGet403_onAdminPages() throws Exception {

        mockMvc.perform(get("/users/add")
                        .with(user("doctor").roles("DOCTOR")))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }

    @Test
    void post_withoutCsrfToken_shouldBeRejected() throws Exception {

        mockMvc.perform(post("/users/delete/1")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }

    @Test
    void post_withCsrfToken_shouldWork() throws Exception {

        mockMvc.perform(post("/users/delete/1")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/users"));

        verify(userService).deleteUser(1L);
    }
}
