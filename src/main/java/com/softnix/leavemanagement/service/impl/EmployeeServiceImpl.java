package com.softnix.leavemanagement.service.impl;

import com.softnix.leavemanagement.dto.request.CreateEmployeeRequest;
import com.softnix.leavemanagement.dto.response.EmployeeResponse;
import com.softnix.leavemanagement.dto.response.LeaveBalanceResponse;
import com.softnix.leavemanagement.entity.Employee;
import com.softnix.leavemanagement.exception.ResourceNotFoundException;
import com.softnix.leavemanagement.repository.EmployeeRepository;
import com.softnix.leavemanagement.service.EmployeeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeServiceImpl.class);

    private final EmployeeRepository employeeRepository;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    @Transactional
    public EmployeeResponse createEmployee(CreateEmployeeRequest request) {
        log.info("Operation: CreateEmployee | Name: {}", request.getName());

        Employee employee = new Employee();
        employee.setName(request.getName().trim());
        employee.setCasualBalance(12);
        employee.setSickBalance(10);

        Employee savedEmployee = employeeRepository.save(employee);

        log.info("Employee created successfully | employeeId: {} | name: '{}' | casualBalance: {} | sickBalance: {}",
                savedEmployee.getEmployeeId(), savedEmployee.getName(),
                savedEmployee.getCasualBalance(), savedEmployee.getSickBalance());

        return mapToEmployeeResponse(savedEmployee);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long employeeId) {
        log.info("Operation: GetEmployeeById | employeeId: {}", employeeId);
        Employee employee = getEmployeeEntityById(employeeId);
        return mapToEmployeeResponse(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public LeaveBalanceResponse getEmployeeBalance(Long employeeId) {
        log.info("Operation: GetEmployeeBalance | employeeId: {}", employeeId);
        Employee employee = getEmployeeEntityById(employeeId);
        return new LeaveBalanceResponse(
                employee.getEmployeeId(),
                employee.getCasualBalance(),
                employee.getSickBalance()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Employee getEmployeeEntityById(Long employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> {
                    log.warn("ResourceNotFound: Employee not found with id: {}", employeeId);
                    return new ResourceNotFoundException("Employee not found with id: " + employeeId);
                });
    }

    private EmployeeResponse mapToEmployeeResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getEmployeeId(),
                employee.getName(),
                employee.getCasualBalance(),
                employee.getSickBalance()
        );
    }
}
