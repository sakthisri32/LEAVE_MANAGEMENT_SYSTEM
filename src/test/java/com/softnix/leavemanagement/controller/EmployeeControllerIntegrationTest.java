package com.softnix.leavemanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.softnix.leavemanagement.dto.request.CreateEmployeeRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EmployeeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /api/employees - Should create employee with initial balances 12 and 10")
    void testCreateEmployee_Success() throws Exception {
        CreateEmployeeRequest request = new CreateEmployeeRequest("Sakthisri");

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeId", notNullValue()))
                .andExpect(jsonPath("$.name", is("Sakthisri")))
                .andExpect(jsonPath("$.casualBalance", is(12)))
                .andExpect(jsonPath("$.sickBalance", is(10)));
    }

    @Test
    @DisplayName("POST /api/employees - Blank name should return 400 Bad Request")
    void testCreateEmployee_BlankName_BadRequest() throws Exception {
        CreateEmployeeRequest request = new CreateEmployeeRequest("   ");

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("BAD_REQUEST")))
                .andExpect(jsonPath("$.validationErrors", notNullValue()));
    }

    @Test
    @DisplayName("GET /api/employees/{id} - Should return 404 for non-existent employee")
    void testGetEmployee_NotFound() throws Exception {
        mockMvc.perform(get("/api/employees/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("NOT_FOUND")))
                .andExpect(jsonPath("$.message", containsString("Employee not found with id: 99999")));
    }
}
