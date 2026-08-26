package com.softnix.leavemanagement.service;

import com.softnix.leavemanagement.dto.request.ApplyLeaveRequest;
import com.softnix.leavemanagement.dto.request.LeaveDecisionRequest;
import com.softnix.leavemanagement.dto.response.LeaveRequestResponse;
import com.softnix.leavemanagement.entity.Employee;
import com.softnix.leavemanagement.entity.LeaveRequest;
import com.softnix.leavemanagement.enums.DecisionType;
import com.softnix.leavemanagement.enums.LeaveStatus;
import com.softnix.leavemanagement.enums.LeaveType;
import com.softnix.leavemanagement.exception.InsufficientLeaveBalanceException;
import com.softnix.leavemanagement.exception.InvalidLeaveRequestException;
import com.softnix.leavemanagement.exception.InvalidLeaveStatusException;
import com.softnix.leavemanagement.exception.OverlappingLeaveException;
import com.softnix.leavemanagement.exception.ResourceNotFoundException;
import com.softnix.leavemanagement.repository.EmployeeRepository;
import com.softnix.leavemanagement.repository.LeaveRequestRepository;
import com.softnix.leavemanagement.service.impl.LeaveServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaveServiceTest {

    @Mock
    private LeaveRequestRepository leaveRequestRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private LeaveServiceImpl leaveService;

    private Employee employee;

    @BeforeEach
    void setUp() {
        employee = new Employee(1L, "Sakthisri", 12, 10);
    }

    @Test
    @DisplayName("Should apply leave successfully with server-side days calculation and PENDING status")
    void testApplyLeave_Success() {
        ApplyLeaveRequest request = new ApplyLeaveRequest(
                1L, LeaveType.CASUAL,
                LocalDate.of(2026, 8, 27),
                LocalDate.of(2026, 8, 29),
                "Personal work"
        );

        when(employeeService.getEmployeeEntityById(1L)).thenReturn(employee);
        when(leaveRequestRepository.findOverlappingLeaves(eq(1L), any(), any(), any()))
                .thenReturn(Collections.emptyList());

        LeaveRequest savedRequest = new LeaveRequest(
                employee, LeaveType.CASUAL,
                LocalDate.of(2026, 8, 27),
                LocalDate.of(2026, 8, 29),
                3, "Personal work"
        );
        savedRequest.setRequestId(100L);

        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenReturn(savedRequest);

        LeaveRequestResponse response = leaveService.applyLeave(request);

        assertThat(response).isNotNull();
        assertThat(response.getRequestId()).isEqualTo(100L);
        assertThat(response.getRequestedDays()).isEqualTo(3);
        assertThat(response.getStatus()).isEqualTo(LeaveStatus.PENDING);
        assertThat(response.getType()).isEqualTo(LeaveType.CASUAL);
        assertThat(response.getEmployeeName()).isEqualTo("Sakthisri");
    }

    @Test
    @DisplayName("Should throw InvalidLeaveRequestException when fromDate is after toDate")
    void testApplyLeave_FromDateAfterToDate() {
        ApplyLeaveRequest request = new ApplyLeaveRequest(
                1L, LeaveType.CASUAL,
                LocalDate.of(2026, 8, 30),
                LocalDate.of(2026, 8, 27),
                "Invalid dates"
        );

        when(employeeService.getEmployeeEntityById(1L)).thenReturn(employee);

        assertThatThrownBy(() -> leaveService.applyLeave(request))
                .isInstanceOf(InvalidLeaveRequestException.class)
                .hasMessageContaining("cannot be after toDate");
    }

    @Test
    @DisplayName("Should throw InsufficientLeaveBalanceException when requestedDays exceeds available balance")
    void testApplyLeave_InsufficientBalance() {
        // Employee has 12 casual days, requesting 15 days (2026-08-01 to 2026-08-15)
        ApplyLeaveRequest request = new ApplyLeaveRequest(
                1L, LeaveType.CASUAL,
                LocalDate.of(2026, 8, 1),
                LocalDate.of(2026, 8, 15),
                "Long vacation"
        );

        when(employeeService.getEmployeeEntityById(1L)).thenReturn(employee);

        assertThatThrownBy(() -> leaveService.applyLeave(request))
                .isInstanceOf(InsufficientLeaveBalanceException.class)
                .hasMessageContaining("Insufficient CASUAL leave balance. Requested: 15 days, Available: 12 days");
    }

    @Test
    @DisplayName("Should throw OverlappingLeaveException when overlapping with an active leave (Innovation 1)")
    void testApplyLeave_OverlappingLeave() {
        ApplyLeaveRequest request = new ApplyLeaveRequest(
                1L, LeaveType.CASUAL,
                LocalDate.of(2026, 8, 28),
                LocalDate.of(2026, 8, 30),
                "Overlapping"
        );

        when(employeeService.getEmployeeEntityById(1L)).thenReturn(employee);

        LeaveRequest existingRequest = new LeaveRequest(
                employee, LeaveType.CASUAL,
                LocalDate.of(2026, 8, 27),
                LocalDate.of(2026, 8, 29),
                3, "Existing"
        );
        existingRequest.setStatus(LeaveStatus.PENDING);

        when(leaveRequestRepository.findOverlappingLeaves(eq(1L), any(), any(), any()))
                .thenReturn(List.of(existingRequest));

        assertThatThrownBy(() -> leaveService.applyLeave(request))
                .isInstanceOf(OverlappingLeaveException.class)
                .hasMessageContaining("overlapping this date range");
    }

    @Test
    @DisplayName("Should approve leave request and deduct balance correctly")
    void testProcessDecision_Approve_DeductsBalance() {
        LeaveRequest pendingRequest = new LeaveRequest(
                employee, LeaveType.CASUAL,
                LocalDate.of(2026, 8, 27),
                LocalDate.of(2026, 8, 29),
                3, "Personal work"
        );
        pendingRequest.setRequestId(10L);
        pendingRequest.setStatus(LeaveStatus.PENDING);

        when(leaveRequestRepository.findById(10L)).thenReturn(Optional.of(pendingRequest));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenAnswer(i -> i.getArguments()[0]);

        LeaveDecisionRequest decisionRequest = new LeaveDecisionRequest(DecisionType.APPROVED);
        LeaveRequestResponse response = leaveService.processDecision(10L, decisionRequest);

        assertThat(response.getStatus()).isEqualTo(LeaveStatus.APPROVED);
        assertThat(employee.getCasualBalance()).isEqualTo(9); // 12 - 3 = 9
        assertThat(employee.getSickBalance()).isEqualTo(10);  // Unchanged

        verify(employeeRepository, times(1)).save(employee);
        verify(leaveRequestRepository, times(1)).save(pendingRequest);
    }

    @Test
    @DisplayName("Should reject leave request without altering balance")
    void testProcessDecision_Reject_PreservesBalance() {
        LeaveRequest pendingRequest = new LeaveRequest(
                employee, LeaveType.SICK,
                LocalDate.of(2026, 9, 1),
                LocalDate.of(2026, 9, 3),
                3, "Fever"
        );
        pendingRequest.setRequestId(20L);
        pendingRequest.setStatus(LeaveStatus.PENDING);

        when(leaveRequestRepository.findById(20L)).thenReturn(Optional.of(pendingRequest));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenAnswer(i -> i.getArguments()[0]);

        LeaveDecisionRequest decisionRequest = new LeaveDecisionRequest(DecisionType.REJECTED);
        LeaveRequestResponse response = leaveService.processDecision(20L, decisionRequest);

        assertThat(response.getStatus()).isEqualTo(LeaveStatus.REJECTED);
        assertThat(employee.getSickBalance()).isEqualTo(10);  // Preserved
        assertThat(employee.getCasualBalance()).isEqualTo(12); // Preserved

        verify(employeeRepository, never()).save(employee);
    }

    @Test
    @DisplayName("Should throw InvalidLeaveStatusException when attempting decision on already APPROVED request")
    void testProcessDecision_AlreadyApproved() {
        LeaveRequest approvedRequest = new LeaveRequest(
                employee, LeaveType.CASUAL,
                LocalDate.of(2026, 8, 27),
                LocalDate.of(2026, 8, 29),
                3, "Vacation"
        );
        approvedRequest.setRequestId(30L);
        approvedRequest.setStatus(LeaveStatus.APPROVED);

        when(leaveRequestRepository.findById(30L)).thenReturn(Optional.of(approvedRequest));

        LeaveDecisionRequest decisionRequest = new LeaveDecisionRequest(DecisionType.APPROVED);

        assertThatThrownBy(() -> leaveService.processDecision(30L, decisionRequest))
                .isInstanceOf(InvalidLeaveStatusException.class)
                .hasMessageContaining("Leave request is already APPROVED and cannot be processed again");
    }

    @Test
    @DisplayName("Should throw InvalidLeaveStatusException when attempting decision on already REJECTED request")
    void testProcessDecision_AlreadyRejected() {
        LeaveRequest rejectedRequest = new LeaveRequest(
                employee, LeaveType.CASUAL,
                LocalDate.of(2026, 8, 27),
                LocalDate.of(2026, 8, 29),
                3, "Vacation"
        );
        rejectedRequest.setRequestId(40L);
        rejectedRequest.setStatus(LeaveStatus.REJECTED);

        when(leaveRequestRepository.findById(40L)).thenReturn(Optional.of(rejectedRequest));

        LeaveDecisionRequest decisionRequest = new LeaveDecisionRequest(DecisionType.REJECTED);

        assertThatThrownBy(() -> leaveService.processDecision(40L, decisionRequest))
                .isInstanceOf(InvalidLeaveStatusException.class)
                .hasMessageContaining("Leave request is already REJECTED and cannot be processed again");
    }

    @Test
    @DisplayName("Should retrieve leave history ordered by fromDate DESC (Innovation 5)")
    void testGetLeaveHistory_OrderedDesc() {
        LeaveRequest req1 = new LeaveRequest(employee, LeaveType.CASUAL, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 2), 2, "Trip");
        req1.setRequestId(1L);
        LeaveRequest req2 = new LeaveRequest(employee, LeaveType.SICK, LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 2), 2, "Flu");
        req2.setRequestId(2L);

        when(employeeService.getEmployeeEntityById(1L)).thenReturn(employee);
        when(leaveRequestRepository.findByEmployee_EmployeeIdOrderByFromDateDesc(1L))
                .thenReturn(List.of(req1, req2));

        List<LeaveRequestResponse> history = leaveService.getLeaveHistoryByEmployeeId(1L);

        assertThat(history).hasSize(2);
        assertThat(history.get(0).getFromDate()).isEqualTo(LocalDate.of(2026, 9, 1));
        assertThat(history.get(1).getFromDate()).isEqualTo(LocalDate.of(2026, 8, 1));
    }
}
