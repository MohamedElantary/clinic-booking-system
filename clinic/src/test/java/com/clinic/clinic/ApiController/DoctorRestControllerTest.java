package com.clinic.clinic.ApiController;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.clinic.clinic.Service.DoctorService;
import com.clinic.clinic.dto.DoctorRequest;
import com.clinic.clinic.dto.DoctorResponse;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.exception.InvalidRequestException;
import com.clinic.clinic.exception.ResourceNotFoundException;

@WebMvcTest (DoctorRestController.class)
class DoctorRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DoctorService doctorService;

    private static final String JSON = """
            {"fullName": "Dr. Ali", "phone": "01012345678",
             "userId": 2, "specializationId": 1}
            """;

    private DoctorResponse response() {
        return new DoctorResponse(1L, "Dr. Ali", "01012345678", 2L, 1L, "Cardiology");
    }

    @Test
    void findAll_shouldReturn200_withSpecializationName() throws Exception {
        when(doctorService.findAll()).thenReturn(List.of(response()));

        mockMvc.perform(get("/api/doctors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fullName").value("Dr. Ali"))
                .andExpect(jsonPath("$[0].specializationName").value("Cardiology"));
    }

    @Test
    void findById_shouldReturn404_whenNotFound() throws Exception {
        when(doctorService.findById(99L))
                .thenThrow(new ResourceNotFoundException("Doctor Not Found"));

        mockMvc.perform(get("/api/doctors/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Doctor Not Found"));
    }

    @Test
    void add_shouldReturn201() throws Exception {
        when(doctorService.addDoctor(any(DoctorRequest.class))).thenReturn(response());

        mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void add_shouldReturn409_whenUserAlreadyLinked() throws Exception {
        when(doctorService.addDoctor(any(DoctorRequest.class)))
                .thenThrow(new DuplicateResourceException("User is already linked to another doctor"));

        mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isConflict());
    }

    @Test
    void add_shouldReturn400_whenRoleIsWrong() throws Exception {
        when(doctorService.addDoctor(any(DoctorRequest.class)))
                .thenThrow(new InvalidRequestException("User must have DOCTOR role"));

        mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void add_shouldReturn404_whenSpecializationNotFound() throws Exception {
        when(doctorService.addDoctor(any(DoctorRequest.class)))
                .thenThrow(new ResourceNotFoundException("Specialization Not Found"));

        mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void update_shouldReturn200() throws Exception {
        when(doctorService.updateDoctor(eq(1L), any(DoctorRequest.class)))
                .thenReturn(response());

        mockMvc.perform(put("/api/doctors/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isOk());
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/doctors/1"))
                .andExpect(status().isNoContent());

        verify(doctorService).deleteDoctor(1L);
    }
}