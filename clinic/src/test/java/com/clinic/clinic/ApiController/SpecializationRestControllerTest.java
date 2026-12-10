package com.clinic.clinic.ApiController;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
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

import com.clinic.clinic.Service.SpecializationService;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.exception.ResourceNotFoundException;
import com.clinic.clinic.model.Specialization;

@WebMvcTest(SpecializationRestController.class)
class SpecializationRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SpecializationService specializationService;

    private Specialization spec(Long id, String name) {
        Specialization s = new Specialization();
        s.setId(id);
        s.setName(name);
        return s;
    }

    @Test
    void findAll_shouldReturn200() throws Exception {
        when(specializationService.findAll()).thenReturn(List.of(spec(1L, "Cardiology")));

        mockMvc.perform(get("/api/specializations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Cardiology"));
    }

    @Test
    void findById_shouldReturn404_whenNotFound() throws Exception {
        when(specializationService.findById(99L))
                .thenThrow(new ResourceNotFoundException("Specialization Not Found"));

        mockMvc.perform(get("/api/specializations/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Specialization Not Found"));
    }

    @Test
    void add_shouldReturn201() throws Exception {
        when(specializationService.addSpecialization(any(Specialization.class)))
                .thenReturn(spec(1L, "Cardiology"));

        mockMvc.perform(post("/api/specializations")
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
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Eyes\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Eyes"));
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/specializations/1"))
                .andExpect(status().isNoContent());

        verify(specializationService).deleteSpecialization(1L);
    }

    // 🔸 بتحتاج فحص الأطباء في deleteSpecialization
    @Test
    void delete_shouldReturn409_whenDoctorsAssigned() throws Exception {
        doThrow(new DuplicateResourceException("Cannot delete specialization"))
                .when(specializationService).deleteSpecialization(1L);

        mockMvc.perform(delete("/api/specializations/1"))
                .andExpect(status().isConflict());
    }
}