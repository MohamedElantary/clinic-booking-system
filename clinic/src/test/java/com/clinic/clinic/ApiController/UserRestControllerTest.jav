package com.clinic.clinic.ApiController;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.exception.ResourceNotFoundException;


import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.clinic.clinic.Service.UserService;
import com.clinic.clinic.model.User;

@WebMvcTest(UserRestController.class)
class UserRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void findAll_shouldReturn200_withoutPassword() throws Exception {
// findAll: اختبار جلب كل المستخدمين.
// shouldReturn200: المفروض يرجع HTTP 200.
// withoutPassword: المفروض الـ Password مش يظهر في الـ Response.
        when(userService.findAll()).thenReturn(
                List.of(new User(1L, "a@clinic.com", "secret", User.Role.PATIENT)));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("a@clinic.com"))
                .andExpect(jsonPath("$[0].role").value("PATIENT"))
                .andExpect(jsonPath("$[0].password").doesNotExist());
    }

    @Test
    void findById_shouldReturnUser() throws Exception {
        when(userService.findById(1L)).thenReturn(
                new User(1L, "a@clinic.com", "secret", User.Role.DOCTOR));

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void addUser_shouldReturn201() throws Exception {
        when(userService.addUser(any(User.class))).thenReturn(
                new User(5L, "new@clinic.com", "secret", User.Role.PATIENT));

        String json = """
                {"email": "new@clinic.com", "password": "secret", "role": "PATIENT"}
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void deleteUser_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());

        verify(userService).deleteUser(1L);
    }

    @Test
void findById_shouldReturn404_whenNotFound() throws Exception {
    when(userService.findById(99L))
            .thenThrow(new ResourceNotFoundException("User Not Found"));

    mockMvc.perform(get("/api/users/99"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.message").value("User Not Found"));
}

@Test
void addUser_shouldReturn409_whenEmailExists() throws Exception {
    when(userService.addUser(any(User.class)))
            .thenThrow(new DuplicateResourceException("Email already exists!"));

    String json = """
            {"email": "dup@clinic.com", "password": "secret", "role": "PATIENT"}
            """;
 
    mockMvc.perform(post("/api/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409));
}
}