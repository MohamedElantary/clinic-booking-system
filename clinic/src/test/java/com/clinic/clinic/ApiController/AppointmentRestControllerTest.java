package com.clinic.clinic.ApiController;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.clinic.clinic.Service.AppointmentService;
import com.clinic.clinic.dto.AppointmentRequest;
import com.clinic.clinic.dto.AppointmentResponse;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.exception.InvalidRequestException;
import com.clinic.clinic.exception.ResourceNotFoundException;
import com.clinic.clinic.model.AppointmentStatus;

@WebMvcTest (AppointmentRestController.class)
class AppointmentRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AppointmentService appointmentService;

    private static final String JSON = """
            {"appointmentTime": "2030-01-01T10:00:00", "doctorId": 1, "patientId": 2}
            """;

    private AppointmentResponse response(AppointmentStatus status) {
        return new AppointmentResponse(1L, LocalDateTime.of(2030, 1, 1, 10, 0),
                status, 1L, "Dr. Ali", 2L, "Ahmed");
    }

    @Test
    void findAll_shouldReturn200() throws Exception {
        when(appointmentService.findAll())
                .thenReturn(List.of(response(AppointmentStatus.PENDING)));

        mockMvc.perform(get("/api/appointments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].doctorName").value("Dr. Ali"))
                .andExpect(jsonPath("$[0].patientName").value("Ahmed"))
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }

    @Test
    void findById_shouldReturn404_whenNotFound() throws Exception {
        when(appointmentService.findById(99L))
                .thenThrow(new ResourceNotFoundException("Appointment Not Found"));

        mockMvc.perform(get("/api/appointments/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Appointment Not Found"));
    }

    @Test
    void add_shouldReturn201() throws Exception {
        when(appointmentService.addAppointment(any(AppointmentRequest.class)))
                .thenReturn(response(AppointmentStatus.PENDING));

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void add_shouldReturn409_whenDoctorBooked() throws Exception {
        when(appointmentService.addAppointment(any(AppointmentRequest.class)))
                .thenThrow(new DuplicateResourceException("Doctor is already booked at this time"));

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isConflict());
    }

    @Test
    void add_shouldReturn400_whenTimeInPast() throws Exception {
        when(appointmentService.addAppointment(any(AppointmentRequest.class)))
                .thenThrow(new InvalidRequestException("Appointment time must be in the future"));

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void confirm_shouldReturn200() throws Exception {
        when(appointmentService.confirmAppointment(1L))
                .thenReturn(response(AppointmentStatus.CONFIRMED));

        mockMvc.perform(patch("/api/appointments/1/confirm"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void confirm_shouldReturn400_whenNotPending() throws Exception {
        when(appointmentService.confirmAppointment(1L))
                .thenThrow(new InvalidRequestException("Only pending appointments can be confirmed"));

        mockMvc.perform(patch("/api/appointments/1/confirm"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cancel_shouldReturn200() throws Exception {
        when(appointmentService.cancelAppointment(1L))
                .thenReturn(response(AppointmentStatus.CANCELLED));

        mockMvc.perform(patch("/api/appointments/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/appointments/1"))
                .andExpect(status().isNoContent());

        verify(appointmentService).deleteAppointment(1L);
    }
}