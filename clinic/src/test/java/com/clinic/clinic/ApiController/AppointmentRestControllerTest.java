package com.clinic.clinic.ApiController;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;

import com.clinic.clinic.Service.AppointmentService;
import com.clinic.clinic.dto.AppointmentRequest;
import com.clinic.clinic.dto.AppointmentResponse;
import com.clinic.clinic.exception.AccessForbiddenException;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.exception.InvalidRequestException;
import com.clinic.clinic.exception.ResourceNotFoundException;
import com.clinic.clinic.model.AppointmentStatus;
import com.clinic.clinic.security.CustomUserDetailsService;
import com.clinic.clinic.security.JwtService;
import com.clinic.clinic.security.SecurityConfig;

@WebMvcTest(AppointmentRestController.class)
@Import(SecurityConfig.class)
class AppointmentRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AppointmentService appointmentService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private static final String JSON = """
            {"appointmentTime": "2030-01-01T10:00:00", "doctorId": 1}
            """;

    private AppointmentResponse response(AppointmentStatus status) {
        return new AppointmentResponse(1L, LocalDateTime.of(2030, 1, 1, 10, 0),
                status, 1L, "Dr. Ali", 2L, "Ahmed");
    }

    // ---------- القراءة ----------

    @Test
    @WithMockUser(roles = "PATIENT")
    void findAll_shouldReturn200() throws Exception {
        when(appointmentService.findAll(any(Authentication.class)))
                .thenReturn(List.of(response(AppointmentStatus.PENDING)));

        mockMvc.perform(get("/api/appointments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].doctorName").value("Dr. Ali"))
                .andExpect(jsonPath("$[0].patientName").value("Ahmed"))
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void findById_shouldReturn404_whenNotFound() throws Exception {
        when(appointmentService.findById(eq(99L), any(Authentication.class)))
                .thenThrow(new ResourceNotFoundException("Appointment Not Found"));

        mockMvc.perform(get("/api/appointments/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Appointment Not Found"));
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void findById_shouldReturn403_whenNotOwner() throws Exception {
        when(appointmentService.findById(eq(1L), any(Authentication.class)))
                .thenThrow(new AccessForbiddenException("You are not allowed to access this appointment"));

        mockMvc.perform(get("/api/appointments/1"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    // ---------- الحجز ----------

    @Test
    @WithMockUser(roles = "PATIENT")
    void add_asPatient_shouldReturn201_withoutPatientId() throws Exception {
        when(appointmentService.addAppointment(any(AppointmentRequest.class), any(Authentication.class)))
                .thenReturn(response(AppointmentStatus.PENDING));

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void add_asAdmin_shouldReturn201() throws Exception {
        when(appointmentService.addAppointment(any(AppointmentRequest.class), any(Authentication.class)))
                .thenReturn(response(AppointmentStatus.PENDING));

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"appointmentTime": "2030-01-01T10:00:00",
                                 "doctorId": 1, "patientId": 2}
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void add_shouldReturn409_whenDoctorBooked() throws Exception {
        when(appointmentService.addAppointment(any(AppointmentRequest.class), any(Authentication.class)))
                .thenThrow(new DuplicateResourceException("Doctor is already booked at this time"));

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void add_shouldReturn400_whenTimeInPast() throws Exception {
        when(appointmentService.addAppointment(any(AppointmentRequest.class), any(Authentication.class)))
                .thenThrow(new InvalidRequestException("Appointment time must be in the future"));

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "DOCTOR")
    void add_asDoctor_shouldReturn403() throws Exception {
        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isForbidden());

        verifyNoInteractions(appointmentService);
    }

    // ---------- التعديل ----------

    @Test
    @WithMockUser(roles = "PATIENT")
    void update_asPatient_shouldReturn200() throws Exception {
        when(appointmentService.updateAppointment(eq(1L), any(AppointmentRequest.class),
                any(Authentication.class)))
                .thenReturn(response(AppointmentStatus.PENDING));

        mockMvc.perform(put("/api/appointments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "DOCTOR")
    void update_asDoctor_shouldReturn403() throws Exception {
        mockMvc.perform(put("/api/appointments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isForbidden());

        verifyNoInteractions(appointmentService);
    }

    // ---------- التأكيد ----------

    @Test
    @WithMockUser(roles = "DOCTOR")
    void confirm_asDoctor_shouldReturn200() throws Exception {
        when(appointmentService.confirmAppointment(eq(1L), any(Authentication.class)))
                .thenReturn(response(AppointmentStatus.CONFIRMED));

        mockMvc.perform(patch("/api/appointments/1/confirm"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void confirm_asAdmin_shouldReturn200() throws Exception {
        when(appointmentService.confirmAppointment(eq(1L), any(Authentication.class)))
                .thenReturn(response(AppointmentStatus.CONFIRMED));

        mockMvc.perform(patch("/api/appointments/1/confirm"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void confirm_asPatient_shouldReturn403() throws Exception {
        mockMvc.perform(patch("/api/appointments/1/confirm"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(appointmentService);
    }

    @Test
    @WithMockUser(roles = "DOCTOR")
    void confirm_shouldReturn400_whenNotPending() throws Exception {
        when(appointmentService.confirmAppointment(eq(1L), any(Authentication.class)))
                .thenThrow(new InvalidRequestException("Only pending appointments can be confirmed"));

        mockMvc.perform(patch("/api/appointments/1/confirm"))
                .andExpect(status().isBadRequest());
    }

    // ---------- الإلغاء ----------

    @Test
    @WithMockUser(roles = "PATIENT")
    void cancel_asPatient_shouldReturn200() throws Exception {
        when(appointmentService.cancelAppointment(eq(1L), any(Authentication.class)))
                .thenReturn(response(AppointmentStatus.CANCELLED));

        mockMvc.perform(patch("/api/appointments/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    @WithAnonymousUser
    void cancel_anonymous_shouldReturn401() throws Exception {
        mockMvc.perform(patch("/api/appointments/1/cancel"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(appointmentService);
    }

    // ---------- الحذف ----------

    @Test
    @WithMockUser(roles = "ADMIN")
    void delete_asAdmin_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/appointments/1"))
                .andExpect(status().isNoContent());

        verify(appointmentService).deleteAppointment(1L);
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void delete_asPatient_shouldReturn403() throws Exception {
        mockMvc.perform(delete("/api/appointments/1"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(appointmentService);
    }

    @Test
    @WithMockUser(roles = "DOCTOR")
    void delete_asDoctor_shouldReturn403() throws Exception {
        mockMvc.perform(delete("/api/appointments/1"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(appointmentService);
    }

    @Test
    @WithAnonymousUser
    void anonymous_shouldGet401_onList() throws Exception {
        mockMvc.perform(get("/api/appointments"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(appointmentService);
    }
}