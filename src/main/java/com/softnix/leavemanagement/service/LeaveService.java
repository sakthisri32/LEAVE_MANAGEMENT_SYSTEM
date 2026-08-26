package com.softnix.leavemanagement.service;

import com.softnix.leavemanagement.dto.request.ApplyLeaveRequest;
import com.softnix.leavemanagement.dto.request.LeaveDecisionRequest;
import com.softnix.leavemanagement.dto.response.LeaveRequestResponse;

import java.util.List;

public interface LeaveService {

    /**
     * Apply for a new leave request.
     * Server calculates requestedDays and sets status to PENDING.
     * Validates balance and checks for overlapping leave periods.
     */
    LeaveRequestResponse applyLeave(ApplyLeaveRequest request);

    /**
     * Approve or reject a leave request.
     * Atomically validates PENDING status, re-verifies balance, deducts balance on approval,
     * and preserves balance on rejection.
     */
    LeaveRequestResponse processDecision(Long requestId, LeaveDecisionRequest decisionRequest);

    /**
     * Retrieve all leave requests for an employee ordered by fromDate descending.
     */
    List<LeaveRequestResponse> getLeaveHistoryByEmployeeId(Long employeeId);
}
