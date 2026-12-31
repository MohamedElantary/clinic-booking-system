package com.clinic.clinic.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;


import org.springframework.context.annotation.Import;
import org.springframework.security.core.Authentication;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.clinic.clinic.Service.AppointmentService;
import com.clinic.clinic.Service.DoctorService;
import com.clinic.clinic.Service.PatientService;
import com.clinic.clinic.dto.AppointmentRequest;
import com.clinic.clinic.dto.AppointmentResponse;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.exception.InvalidRequestException;
import com.clinic.clinic.exception.ResourceNotFoundException;
import com.clinic.clinic.model.AppointmentStatus;
import com.clinic.clinic.security.CustomUserDetailsService;
import com.clinic.clinic.security.JwtService;
import com.clinic.clinic.security.SecurityConfig;

@WebMvcTest(AppointmentController.class)
@Import(SecurityConfig.class)
class AppointmentControllerTest {

    private static final String PAST_MESSAGE = "Appointment time must be in the future";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AppointmentService appointmentService;

    @MockitoBean
    private DoctorService doctorService;

    @MockitoBean
    private PatientService patientService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private AppointmentResponse response() {
        return new AppointmentResponse(1L, LocalDateTime.of(2030, 1, 1, 10, 0),
                AppointmentStatus.PENDING, 1L, "Dr. Ali", 2L, "Ahmed");
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void list_shouldShowAppointments() throws Exception {
        when(appointmentService.findAll(any(Authentication.class)))
                .thenReturn(List.of(response()));

        mockMvc.perform(get("/appointments"))
                .andExpect(status().isOk())
                .andExpect(view().name("Appointments/appointments"))
                .andExpect(model().attribute("role", "PATIENT"))
                .andExpect(content().string(containsString("Dr. Ali")));
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void addForm_shouldOpen_forPatient() throws Exception {
        mockMvc.perform(get("/appointments/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("Appointments/add-appointment"))
                .andExpect(model().attributeExists("doctors"))
                .andExpect(model().attribute("isAdmin", false));
    }

    @Test
    @WithMockUser(roles = "DOCTOR")
    void addForm_shouldBeForbidden_forDoctor() throws Exception {
        mockMvc.perform(get("/appointments/add"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(appointmentService);
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void save_shouldRedirect_onSuccess() throws Exception {
        when(appointmentService.addAppointment(any(AppointmentRequest.class), any(Authentication.class)))
                .thenReturn(response());

        mockMvc.perform(post("/appointments/save")
                        .with(csrf())
                        .param("doctorId", "1")
                        .param("appointmentTime", "2030-01-01T10:00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appointments"));
    }

@Test
@WithMockUser(roles = "PATIENT")
void save_shouldShowTheErrorMessage_whenTheTimeIsInThePast() throws Exception {

    mockMvc.perform(post("/appointments/save")
                    .with(csrf())
                    .param("doctorId", "1")
                    .param("appointmentTime", "2020-01-01T10:00"))
            .andExpect(status().isOk())
            .andExpect(view().name("Appointments/add-appointment"))
            .andExpect(model().attributeHasFieldErrors(
                    "appointment", "appointmentTime"));

    verifyNoInteractions(appointmentService);
}

    @Test
    @WithMockUser(roles = "PATIENT")
    void save_shouldShowTheErrorMessage_whenTheDoctorIsBooked() throws Exception {
        when(appointmentService.addAppointment(any(AppointmentRequest.class), any(Authentication.class)))
                .thenThrow(new DuplicateResourceException("Doctor is already booked at this time"));

        mockMvc.perform(post("/appointments/save")
                        .with(csrf())
                        .param("doctorId", "1")
                        .param("appointmentTime", "2030-01-01T10:00"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Doctor is already booked at this time")));
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void confirm_asPatient_shouldBeForbidden() throws Exception {
        mockMvc.perform(post("/appointments/confirm/1").with(csrf()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(appointmentService);
    }

    @Test
    @WithMockUser(roles = "DOCTOR")
    void confirm_whenNotPending_shouldRedirectWithFlashError() throws Exception {
        when(appointmentService.confirmAppointment(eq(1L), any(Authentication.class)))
                .thenThrow(new InvalidRequestException("Only pending appointments can be confirmed"));

        mockMvc.perform(post("/appointments/confirm/1").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appointments"))
                .andExpect(flash().attribute("error", "Only pending appointments can be confirmed"));
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void delete_asPatient_shouldBeForbidden() throws Exception {
        mockMvc.perform(post("/appointments/delete/1").with(csrf()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(appointmentService);
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void editForm_shouldRedirect_whenAppointmentIsMissing() throws Exception {
        when(appointmentService.findById(eq(99L), any(Authentication.class)))
                .thenThrow(new ResourceNotFoundException("Appointment Not Found"));

        mockMvc.perform(get("/appointments/edit/99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appointments"));
    }
}