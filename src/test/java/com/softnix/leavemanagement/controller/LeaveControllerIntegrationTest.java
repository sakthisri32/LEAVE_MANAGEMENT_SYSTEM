package com.softnix.leavemanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.softnix.leavemanagement.dto.request.ApplyLeaveRequest;
import com.softnix.leavemanagement.dto.request.CreateEmployeeRequest;
import com.softnix.leavemanagement.dto.request.LeaveDecisionRequest;
import com.softnix.leavemanagement.dto.response.EmployeeResponse;
import com.softnix.leavemanagement.dto.response.LeaveRequestResponse;
import com.softnix.leavemanagement.enums.DecisionType;
import com.softnix.leavemanagement.enums.LeaveStatus;
import com.softnix.leavemanagement.enums.LeaveType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LeaveControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private Long createTestEmployee(String name) throws Exception {
        CreateEmployeeRequest request = new CreateEmployeeRequest(name);
        MvcResult result = mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        EmployeeResponse response = objectMapper.readValue(
                result.getResponse().getContentAsString(), EmployeeResponse.class);
        return response.getEmployeeId();
    }

    @Test
    @DisplayName("Complete Workflow: Apply -> Approve -> Deduct Balance -> Check Balance")
    void testCompleteLeaveWorkflow_Approve() throws Exception {
        Long empId = createTestEmployee("Alice");

        // 1. Apply for 3 days Casual Leave (2026-08-27 to 2026-08-29)
        ApplyLeaveRequest applyRequest = new ApplyLeaveRequest(
                empId, LeaveType.CASUAL,
                LocalDate.of(2026, 8, 27),
                LocalDate.of(2026, 8, 29),
                "Family Vacation"
        );

        MvcResult applyResult = mockMvc.perform(post("/api/leaves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(applyRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.requestId", notNullValue()))
                .andExpect(jsonPath("$.requestedDays", is(3)))
                .andExpect(jsonPath("$.status", is("PENDING")))
                .andReturn();

        LeaveRequestResponse leaveResponse = objectMapper.readValue(
                applyResult.getResponse().getContentAsString(), LeaveRequestResponse.class);
        Long reqId = leaveResponse.getRequestId();

        // 2. Approve the leave request
        LeaveDecisionRequest approveDecision = new LeaveDecisionRequest(DecisionType.APPROVED);
        mockMvc.perform(put("/api/leaves/{requestId}/decision", reqId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(approveDecision)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("APPROVED")));

        // 3. Verify deducted balance via Balance API (12 - 3 = 9)
        mockMvc.perform(get("/api/employees/{employeeId}/balance", empId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.casualBalance", is(9)))
                .andExpect(jsonPath("$.sickBalance", is(10)));

        // 4. Try approving again -> Expect 400 BAD_REQUEST
        mockMvc.perform(put("/api/leaves/{requestId}/decision", reqId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(approveDecision)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("cannot be processed again")));
    }

    @Test
    @DisplayName("Workflow: Apply -> Reject -> Balance Unchanged")
    void testCompleteLeaveWorkflow_Reject() throws Exception {
        Long empId = createTestEmployee("Bob");

        ApplyLeaveRequest applyRequest = new ApplyLeaveRequest(
                empId, LeaveType.SICK,
                LocalDate.of(2026, 9, 1),
                LocalDate.of(2026, 9, 3),
                "Mild fever"
        );

        MvcResult applyResult = mockMvc.perform(post("/api/leaves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(applyRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        LeaveRequestResponse leaveResponse = objectMapper.readValue(
                applyResult.getResponse().getContentAsString(), LeaveRequestResponse.class);
        Long reqId = leaveResponse.getRequestId();

        // Reject the leave
        LeaveDecisionRequest rejectDecision = new LeaveDecisionRequest(DecisionType.REJECTED);
        mockMvc.perform(put("/api/leaves/{requestId}/decision", reqId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rejectDecision)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("REJECTED")));

        // Verify balance remains 10
        mockMvc.perform(get("/api/employees/{employeeId}/balance", empId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sickBalance", is(10)))
                .andExpect(jsonPath("$.casualBalance", is(12)));
    }

    @Test
    @DisplayName("Overlapping Leave Prevention (Innovation 1): Conflict returns 409")
    void testOverlappingLeavePrevention() throws Exception {
        Long empId = createTestEmployee("Charlie");

        // First leave: 2026-10-10 to 2026-10-15
        ApplyLeaveRequest firstRequest = new ApplyLeaveRequest(
                empId, LeaveType.CASUAL,
                LocalDate.of(2026, 10, 10),
                LocalDate.of(2026, 10, 15),
                "First trip"
        );
        mockMvc.perform(post("/api/leaves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(firstRequest)))
                .andExpect(status().isCreated());

        // Overlapping leave: 2026-10-12 to 2026-10-18 -> Expect 409 CONFLICT
        ApplyLeaveRequest overlapRequest = new ApplyLeaveRequest(
                empId, LeaveType.CASUAL,
                LocalDate.of(2026, 10, 12),
                LocalDate.of(2026, 10, 18),
                "Overlapping trip"
        );
        mockMvc.perform(post("/api/leaves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(overlapRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.error", is("CONFLICT")))
                .andExpect(jsonPath("$.message", containsString("overlapping this date range")));
    }

    @Test
    @DisplayName("Invalid Date Range: fromDate after toDate returns 400")
    void testInvalidDateRange() throws Exception {
        Long empId = createTestEmployee("David");

        ApplyLeaveRequest invalidRequest = new ApplyLeaveRequest(
                empId, LeaveType.CASUAL,
                LocalDate.of(2026, 11, 20),
                LocalDate.of(2026, 11, 10),
                "Invalid dates"
        );

        mockMvc.perform(post("/api/leaves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", containsString("cannot be after toDate")));
    }

    @Test
    @DisplayName("Leave History (Innovation 5): Returns ordered by fromDate DESC")
    void testLeaveHistoryOrdering() throws Exception {
        Long empId = createTestEmployee("Eve");

        ApplyLeaveRequest reqAugust = new ApplyLeaveRequest(
                empId, LeaveType.CASUAL,
                LocalDate.of(2026, 8, 1),
                LocalDate.of(2026, 8, 2),
                "August trip"
        );
        ApplyLeaveRequest reqSeptember = new ApplyLeaveRequest(
                empId, LeaveType.CASUAL,
                LocalDate.of(2026, 9, 1),
                LocalDate.of(2026, 9, 2),
                "September trip"
        );

        mockMvc.perform(post("/api/leaves").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(reqAugust))).andExpect(status().isCreated());
        mockMvc.perform(post("/api/leaves").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(reqSeptember))).andExpect(status().isCreated());

        mockMvc.perform(get("/api/leaves/employee/{employeeId}", empId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].fromDate", is("2026-09-01")))
                .andExpect(jsonPath("$[1].fromDate", is("2026-08-01")));
    }
}
