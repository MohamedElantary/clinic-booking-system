
package com.clinic.clinic.ApiController;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import com.clinic.clinic.Service.SpecializationService;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.exception.ResourceNotFoundException;
import com.clinic.clinic.model.Specialization;
import com.clinic.clinic.security.CustomUserDetailsService;
import com.clinic.clinic.security.JwtService;
import com.clinic.clinic.security.SecurityConfig;

@WebMvcTest(SpecializationRestController.class)
@Import(SecurityConfig.class)
class SpecializationRestControllerTest {

    private static final String TOKEN = "test-token";
    private static final String EMAIL = "test@example.com";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SpecializationService specializationService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private Specialization spec(Long id, String name) {
        Specialization s = new Specialization();
        s.setId(id);
        s.setName(name);
        return s;
    }

    // تجهيز مستخدم موثّق باستخدام JWT
    private RequestPostProcessor authenticatedAs(String role) {

        when(jwtService.isTokenValid(TOKEN)).thenReturn(true);
        when(jwtService.extractEmail(TOKEN)).thenReturn(EMAIL);

        when(customUserDetailsService.loadUserByUsername(EMAIL))
                .thenReturn(
                        User.withUsername(EMAIL)
                                .password("password")
                                .roles(role)
                                .build()
                );

        return request -> {
            request.addHeader("Authorization", "Bearer " + TOKEN);
            return request;
        };
    }

    @Test
    void findAll_shouldReturn200() throws Exception {

        when(specializationService.findAll())
                .thenReturn(List.of(spec(1L, "Cardiology")));

        mockMvc.perform(get("/api/specializations")
                        .with(authenticatedAs("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Cardiology"));
    }

    @Test
    void findById_shouldReturn404_whenNotFound() throws Exception {

        when(specializationService.findById(99L))
                .thenThrow(new ResourceNotFoundException("Specialization Not Found"));

        mockMvc.perform(get("/api/specializations/99")
                        .with(authenticatedAs("ADMIN")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Specialization Not Found"));
    }

    @Test
    void add_shouldReturn201() throws Exception {

        when(specializationService.addSpecialization(any(Specialization.class)))
                .thenReturn(spec(1L, "Cardiology"));

        mockMvc.perform(post("/api/specializations")
                        .with(authenticatedAs("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Cardiology\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void add_shouldReturn409_whenDuplicate() throws Exception {

        when(specializationService.addSpecialization(any(Specialization.class)))
                .thenThrow(new DuplicateResourceException("Specialization already exists!"));

        mockMvc.perform(post("/api/specializations")
                        .with(authenticatedAs("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Cardiology\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void update_shouldReturn200() throws Exception {

        when(specializationService.updateSpecialization(eq(1L), any(Specialization.class)))
                .thenReturn(spec(1L, "Eyes"));

        mockMvc.perform(put("/api/specializations/1")
                        .with(authenticatedAs("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Eyes\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Eyes"));
    }

    @Test
    void delete_shouldReturn204() throws Exception {

        mockMvc.perform(delete("/api/specializations/1")
                        .with(authenticatedAs("ADMIN")))
                .andExpect(status().isNoContent());

        verify(specializationService).deleteSpecialization(1L);
    }

    @Test
    void delete_shouldReturn409_whenDoctorsAssigned() throws Exception {

        doThrow(new DuplicateResourceException("Cannot delete specialization"))
                .when(specializationService).deleteSpecialization(1L);

        mockMvc.perform(delete("/api/specializations/1")
                        .with(authenticatedAs("ADMIN")))
                .andExpect(status().isConflict());
    }

    // ---------- الصلاحيات ----------

    @Test
    void anonymous_shouldGet401() throws Exception {

        mockMvc.perform(get("/api/specializations"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(specializationService);
    }

    @Test
    void patient_canReadSpecializations() throws Exception {

        when(specializationService.findAll())
                .thenReturn(List.of(spec(1L, "Cardiology")));

        mockMvc.perform(get("/api/specializations")
                        .with(authenticatedAs("PATIENT")))
                .andExpect(status().isOk());
    }

    @Test
    void findAll_shouldReturnOnlyIdAndName() throws Exception {

        when(specializationService.findAll())
                .thenReturn(List.of(spec(1L, "Cardiology")));

        mockMvc.perform(get("/api/specializations")
                        .with(authenticatedAs("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Cardiology"))
                .andExpect(jsonPath("$[0].doctors").doesNotExist());
    }

    @Test
    void add_shouldReturn400_whenNameIsBlank() throws Exception {

        mockMvc.perform(post("/api/specializations")
                        .with(authenticatedAs("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());

        verifyNoInteractions(specializationService);
    }

    @Test
    void patient_shouldGet403_onAdd() throws Exception {

        mockMvc.perform(post("/api/specializations")
                        .with(authenticatedAs("PATIENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Cardiology\"}"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(specializationService);
    }

    @Test
    void doctor_shouldGet403_onDelete() throws Exception {

        mockMvc.perform(delete("/api/specializations/1")
                        .with(authenticatedAs("DOCTOR")))
                .andExpect(status().isForbidden());

        verifyNoInteractions(specializationService);
    }
}
