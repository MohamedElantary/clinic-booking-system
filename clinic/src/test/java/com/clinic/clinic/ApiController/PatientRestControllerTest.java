package com.clinic.clinic.ApiController;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;

import com.clinic.clinic.Service.PatientService;
import com.clinic.clinic.dto.PatientRequest;
import com.clinic.clinic.dto.PatientResponse;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.exception.InvalidRequestException;
import com.clinic.clinic.exception.ResourceNotFoundException;
import com.clinic.clinic.security.CustomUserDetailsService;
import com.clinic.clinic.security.JwtService;
import com.clinic.clinic.security.SecurityConfig;

@WebMvcTest(PatientRestController.class)
@Import(SecurityConfig.class)
@WithMockUser(roles = "ADMIN")
class PatientRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PatientService patientService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private static final String JSON = """
            {"fullName": "Ahmed", "phone": "01012345678",
             "birthDate": "2000-05-20", "userId": 3}
            """;

    private PatientResponse response() {
        return new PatientResponse(1L, "Ahmed", "01012345678", LocalDate.of(2000, 5, 20), 3L);
    }

    @Test
    void findAll_shouldReturn200() throws Exception {
        when(patientService.findAll()).thenReturn(List.of(response()));

        mockMvc.perform(get("/api/patients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fullName").value("Ahmed"))
                .andExpect(jsonPath("$[0].userId").value(3));
    }

    @Test
    void findById_shouldReturn404_whenNotFound() throws Exception {
        when(patientService.findById(99L))
                .thenThrow(new ResourceNotFoundException("Patient Not Found"));

        mockMvc.perform(get("/api/patients/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Patient Not Found"));
    }

    @Test
    void add_shouldReturn201() throws Exception {
        when(patientService.addPatient(any(PatientRequest.class))).thenReturn(response());

        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void add_shouldReturn409_whenUserAlreadyLinked() throws Exception {
        when(patientService.addPatient(any(PatientRequest.class)))
                .thenThrow(new DuplicateResourceException("User is already linked to another patient"));

        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void add_shouldReturn400_whenRoleIsWrong() throws Exception {
        when(patientService.addPatient(any(PatientRequest.class)))
                .thenThrow(new InvalidRequestException("User must have PATIENT role"));

        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void update_shouldReturn200() throws Exception {
        when(patientService.updatePatient(eq(1L), any(PatientRequest.class)))
                .thenReturn(response());

        mockMvc.perform(put("/api/patients/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isOk());
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/patients/1"))
                .andExpect(status().isNoContent());

        verify(patientService).deletePatient(1L);
    }

    // ---------- الصلاحيات ----------

    @Test
    @WithAnonymousUser
    void anonymous_shouldGet401() throws Exception {
        mockMvc.perform(get("/api/patients"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(patientService);
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void patient_shouldGet403_onList() throws Exception {
        mockMvc.perform(get("/api/patients"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(patientService);
    }

    @Test
    @WithMockUser(roles = "DOCTOR")
    void doctor_shouldGet403_onAdd() throws Exception {
        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isForbidden());

        verifyNoInteractions(patientService);
    }
}