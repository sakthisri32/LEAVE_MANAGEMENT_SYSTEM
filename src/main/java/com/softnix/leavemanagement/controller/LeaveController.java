package com.softnix.leavemanagement.controller;

import com.softnix.leavemanagement.dto.request.ApplyLeaveRequest;
import com.softnix.leavemanagement.dto.request.LeaveDecisionRequest;
import com.softnix.leavemanagement.dto.response.ErrorResponse;
import com.softnix.leavemanagement.dto.response.LeaveRequestResponse;
import com.softnix.leavemanagement.service.LeaveService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@Tag(name = "Leave Management", description = "Endpoints for applying for leave, approving/rejecting requests, and viewing leave history")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    @PostMapping
    @Operation(summary = "Apply for leave", description = "Submits a leave request. Backend calculates requestedDays server-side and marks status as PENDING.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Leave request created successfully in PENDING status",
                    content = @Content(schema = @Schema(implementation = LeaveRequestResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error, invalid date range (fromDate > toDate), or insufficient balance",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Employee not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Overlapping leave request conflict",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<LeaveRequestResponse> applyLeave(@Valid @RequestBody ApplyLeaveRequest request) {
        LeaveRequestResponse response = leaveService.applyLeave(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{requestId}/decision")
    @Operation(summary = "Approve or Reject a leave request", description = "Processes a PENDING leave request. APPROVED deducts days from balance; REJECTED leaves balance unchanged.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Leave decision processed successfully",
                    content = @Content(schema = @Schema(implementation = LeaveRequestResponse.class))),
            @ApiResponse(responseCode = "400", description = "Request is not in PENDING state or insufficient balance",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Leave request not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<LeaveRequestResponse> processDecision(
            @PathVariable Long requestId,
            @Valid @RequestBody LeaveDecisionRequest request) {
        LeaveRequestResponse response = leaveService.processDecision(requestId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/employee/{employeeId}")
    @Operation(summary = "Get leave history for an employee", description = "Returns all leave requests associated with the employee ordered by fromDate descending.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Leave history retrieved successfully",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = LeaveRequestResponse.class)))),
            @ApiResponse(responseCode = "404", description = "Employee not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<LeaveRequestResponse>> getLeaveHistoryByEmployeeId(@PathVariable Long employeeId) {
        List<LeaveRequestResponse> response = leaveService.getLeaveHistoryByEmployeeId(employeeId);
        return ResponseEntity.ok(response);
    }
}
