package com.softnix.leavemanagement.service;

import com.softnix.leavemanagement.dto.request.CreateEmployeeRequest;
import com.softnix.leavemanagement.dto.response.EmployeeResponse;
import com.softnix.leavemanagement.dto.response.LeaveBalanceResponse;
import com.softnix.leavemanagement.entity.Employee;

public interface EmployeeService {

    /**
     * Create a new employee with initial balances (Casual: 12, Sick: 10).
     */
    EmployeeResponse createEmployee(CreateEmployeeRequest request);

    /**
     * Get employee details by employeeId.
     */
    EmployeeResponse getEmployeeById(Long employeeId);

    /**
     * Get leave balances for an employee. Fulfills Innovation 2 (Leave Balance API).
     */
    LeaveBalanceResponse getEmployeeBalance(Long employeeId);

    /**
     * Helper to retrieve the raw Employee entity for transactional operations.
     */
    Employee getEmployeeEntityById(Long employeeId);
}
