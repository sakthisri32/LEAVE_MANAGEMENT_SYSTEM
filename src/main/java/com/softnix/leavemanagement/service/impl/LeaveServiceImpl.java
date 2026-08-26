package com.softnix.leavemanagement.service.impl;

import com.softnix.leavemanagement.dto.request.ApplyLeaveRequest;
import com.softnix.leavemanagement.dto.request.LeaveDecisionRequest;
import com.softnix.leavemanagement.dto.response.LeaveRequestResponse;
import com.softnix.leavemanagement.entity.Employee;
import com.softnix.leavemanagement.entity.LeaveRequest;
import com.softnix.leavemanagement.enums.DecisionType;
import com.softnix.leavemanagement.enums.LeaveStatus;
import com.softnix.leavemanagement.enums.LeaveType;
import com.softnix.leavemanagement.exception.InsufficientLeaveBalanceException;
import com.softnix.leavemanagement.exception.InvalidLeaveStatusException;
import com.softnix.leavemanagement.exception.OverlappingLeaveException;
import com.softnix.leavemanagement.exception.ResourceNotFoundException;
import com.softnix.leavemanagement.repository.EmployeeRepository;
import com.softnix.leavemanagement.repository.LeaveRequestRepository;
import com.softnix.leavemanagement.service.EmployeeService;
import com.softnix.leavemanagement.service.LeaveService;
import com.softnix.leavemanagement.util.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LeaveServiceImpl implements LeaveService {

    private static final Logger log = LoggerFactory.getLogger(LeaveServiceImpl.class);

    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeRepository employeeRepository;
    private final EmployeeService employeeService;

    public LeaveServiceImpl(LeaveRequestRepository leaveRequestRepository,
                            EmployeeRepository employeeRepository,
                            EmployeeService employeeService) {
        this.leaveRequestRepository = leaveRequestRepository;
        this.employeeRepository = employeeRepository;
        this.employeeService = employeeService;
    }

    @Override
    @Transactional
    public LeaveRequestResponse applyLeave(ApplyLeaveRequest request) {
        Long employeeId = request.getEmployeeId();
        log.info("Operation: ApplyLeave | employeeId: {} | type: {} | fromDate: {} | toDate: {}",
                employeeId, request.getType(), request.getFromDate(), request.getToDate());

        // 1. Fetch and validate employee exists
        Employee employee = employeeService.getEmployeeEntityById(employeeId);

        // 2. Calculate requestedDays server-side (validates fromDate <= toDate and days > 0)
        int requestedDays = DateUtils.calculateRequestedDays(request.getFromDate(), request.getToDate());

        // 3. Validate against current remaining balance
        int availableBalance = (request.getType() == LeaveType.CASUAL)
                ? employee.getCasualBalance()
                : employee.getSickBalance();

        if (requestedDays > availableBalance) {
            String errorMsg = String.format("Insufficient %s leave balance. Requested: %d days, Available: %d days",
                    request.getType(), requestedDays, availableBalance);
            log.warn("Validation failure: {} | employeeId: {}", errorMsg, employeeId);
            throw new InsufficientLeaveBalanceException(errorMsg);
        }

        // 4. Check for overlapping leave requests (Innovation 1)
        // REJECTED requests are excluded; only PENDING and APPROVED are checked.
        List<LeaveStatus> activeStatuses = Arrays.asList(LeaveStatus.PENDING, LeaveStatus.APPROVED);
        List<LeaveRequest> overlappingLeaves = leaveRequestRepository.findOverlappingLeaves(
                employeeId,
                activeStatuses,
                request.getFromDate(),
                request.getToDate()
        );

        if (!overlappingLeaves.isEmpty()) {
            LeaveRequest existing = overlappingLeaves.get(0);
            String errorMsg = String.format(
                    "Employee already has a leave request overlapping this date range: [%s to %s] with status %s",
                    existing.getFromDate(), existing.getToDate(), existing.getStatus());
            log.warn("Overlapping leave conflict: {} | employeeId: {}", errorMsg, employeeId);
            throw new OverlappingLeaveException(errorMsg);
        }

        // 5. Create and persist leave request with PENDING status
        LeaveRequest leaveRequest = new LeaveRequest();
        leaveRequest.setEmployee(employee);
        leaveRequest.setType(request.getType());
        leaveRequest.setFromDate(request.getFromDate());
        leaveRequest.setToDate(request.getToDate());
        leaveRequest.setRequestedDays(requestedDays);
        leaveRequest.setStatus(LeaveStatus.PENDING);
        leaveRequest.setReason(request.getReason() != null ? request.getReason().trim() : null);

        LeaveRequest savedRequest = leaveRequestRepository.save(leaveRequest);

        log.info("Leave request created successfully | requestId: {} | employeeId: {} | type: {} | requestedDays: {} | status: {}",
                savedRequest.getRequestId(), employeeId, savedRequest.getType(),
                savedRequest.getRequestedDays(), savedRequest.getStatus());

        return mapToLeaveRequestResponse(savedRequest);
    }

    @Override
    @Transactional
    public LeaveRequestResponse processDecision(Long requestId, LeaveDecisionRequest decisionRequest) {
        log.info("Operation: ProcessDecision | requestId: {} | decision: {}", requestId, decisionRequest.getDecision());

        // 1. Load leave request
        LeaveRequest leaveRequest = leaveRequestRepository.findById(requestId)
                .orElseThrow(() -> {
                    log.warn("ResourceNotFound: Leave request not found with id: {}", requestId);
                    return new ResourceNotFoundException("Leave request not found with id: " + requestId);
                });

        // 2. Verify PENDING status
        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {
            String errorMsg = String.format("Leave request is already %s and cannot be processed again", leaveRequest.getStatus());
            log.warn("Invalid state transition attempt: {} | requestId: {}", errorMsg, requestId);
            throw new InvalidLeaveStatusException(errorMsg);
        }

        // 3. Load employee
        Employee employee = leaveRequest.getEmployee();

        // 4. Handle Decision
        if (decisionRequest.getDecision() == DecisionType.APPROVED) {
            // Re-verify sufficient balance at approval time (Innovation 4 Safe Approval)
            int currentBalance = (leaveRequest.getType() == LeaveType.CASUAL)
                    ? employee.getCasualBalance()
                    : employee.getSickBalance();

            int requestedDays = leaveRequest.getRequestedDays();

            if (currentBalance < requestedDays) {
                String errorMsg = String.format("Cannot approve leave. Insufficient %s balance. Requested: %d days, Available: %d days",
                        leaveRequest.getType(), requestedDays, currentBalance);
                log.warn("Approval balance failure: {} | employeeId: {} | requestId: {}", errorMsg, employee.getEmployeeId(), requestId);
                throw new InsufficientLeaveBalanceException(errorMsg);
            }

            // Deduct balance
            if (leaveRequest.getType() == LeaveType.CASUAL) {
                employee.setCasualBalance(currentBalance - requestedDays);
            } else {
                employee.setSickBalance(currentBalance - requestedDays);
            }

            leaveRequest.setStatus(LeaveStatus.APPROVED);
            employeeRepository.save(employee);
            LeaveRequest updatedRequest = leaveRequestRepository.save(leaveRequest);

            log.info("Leave request approved | requestId: {} | employeeId: {} | leaveType: {} | deductedDays: {} | newCasualBalance: {} | newSickBalance: {}",
                    updatedRequest.getRequestId(), employee.getEmployeeId(), updatedRequest.getType(),
                    requestedDays, employee.getCasualBalance(), employee.getSickBalance());

            return mapToLeaveRequestResponse(updatedRequest);

        } else if (decisionRequest.getDecision() == DecisionType.REJECTED) {
            // Rejection: Balance remains unchanged
            leaveRequest.setStatus(LeaveStatus.REJECTED);
            LeaveRequest updatedRequest = leaveRequestRepository.save(leaveRequest);

            log.info("Leave request rejected | requestId: {} | employeeId: {} | leaveType: {} | requestedDays: {} | balance unchanged (casual: {}, sick: {})",
                    updatedRequest.getRequestId(), employee.getEmployeeId(), updatedRequest.getType(),
                    updatedRequest.getRequestedDays(), employee.getCasualBalance(), employee.getSickBalance());

            return mapToLeaveRequestResponse(updatedRequest);
        } else {
            throw new IllegalArgumentException("Unknown decision type: " + decisionRequest.getDecision());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getLeaveHistoryByEmployeeId(Long employeeId) {
        log.info("Operation: GetLeaveHistory | employeeId: {}", employeeId);

        // Verify employee exists
        employeeService.getEmployeeEntityById(employeeId);

        // Fetch ordered by fromDate DESC (Innovation 5)
        List<LeaveRequest> history = leaveRequestRepository.findByEmployee_EmployeeIdOrderByFromDateDesc(employeeId);

        log.info("Retrieved {} leave requests for employeeId: {}", history.size(), employeeId);

        return history.stream()
                .map(this::mapToLeaveRequestResponse)
                .collect(Collectors.toList());
    }

    private LeaveRequestResponse mapToLeaveRequestResponse(LeaveRequest leaveRequest) {
        return new LeaveRequestResponse(
                leaveRequest.getRequestId(),
                leaveRequest.getEmployee().getEmployeeId(),
                leaveRequest.getEmployee().getName(),
                leaveRequest.getType(),
                leaveRequest.getFromDate(),
                leaveRequest.getToDate(),
                leaveRequest.getRequestedDays(),
                leaveRequest.getStatus(),
                leaveRequest.getReason(),
                leaveRequest.getCreatedAt()
        );
    }
}
