package com.softnix.leavemanagement.controller;

import com.softnix.leavemanagement.dto.request.CreateEmployeeRequest;
import com.softnix.leavemanagement.dto.response.EmployeeResponse;
import com.softnix.leavemanagement.dto.response.ErrorResponse;
import com.softnix.leavemanagement.dto.response.LeaveBalanceResponse;
import com.softnix.leavemanagement.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/employees")
@Tag(name = "Employee Management", description = "Endpoints for managing employee records and checking leave balances")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping
    @Operation(summary = "Create an employee", description = "Registers a new employee with initial Casual Leave = 12 days and Sick Leave = 10 days.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Employee created successfully",
                    content = @Content(schema = @Schema(implementation = EmployeeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request payload or blank name",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<EmployeeResponse> createEmployee(@Valid @RequestBody CreateEmployeeRequest request) {
        EmployeeResponse response = employeeService.createEmployee(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{employeeId}")
    @Operation(summary = "Get employee details", description = "Retrieves profile and current leave balances of an employee by ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Employee details retrieved successfully",
                    content = @Content(schema = @Schema(implementation = EmployeeResponse.class))),
            @ApiResponse(responseCode = "404", description = "Employee not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<EmployeeResponse> getEmployeeById(@PathVariable Long employeeId) {
        EmployeeResponse response = employeeService.getEmployeeById(employeeId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{employeeId}/balance")
    @Operation(summary = "Get employee leave balance", description = "Returns available casual and sick leave balances for an employee.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Leave balance retrieved successfully",
                    content = @Content(schema = @Schema(implementation = LeaveBalanceResponse.class))),
            @ApiResponse(responseCode = "404", description = "Employee not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<LeaveBalanceResponse> getEmployeeBalance(@PathVariable Long employeeId) {
        LeaveBalanceResponse response = employeeService.getEmployeeBalance(employeeId);
        return ResponseEntity.ok(response);
    }
}
