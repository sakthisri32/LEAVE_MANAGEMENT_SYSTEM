package com.softnix.leavemanagement.service;

import com.softnix.leavemanagement.dto.request.CreateEmployeeRequest;
import com.softnix.leavemanagement.dto.response.EmployeeResponse;
import com.softnix.leavemanagement.dto.response.LeaveBalanceResponse;
import com.softnix.leavemanagement.entity.Employee;
import com.softnix.leavemanagement.exception.ResourceNotFoundException;
import com.softnix.leavemanagement.repository.EmployeeRepository;
import com.softnix.leavemanagement.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee employee;

    @BeforeEach
    void setUp() {
        employee = new Employee(1L, "Sakthisri", 12, 10);
    }

    @Test
    @DisplayName("Should create employee with default balances 12 casual and 10 sick")
    void testCreateEmployee_Success() {
        CreateEmployeeRequest request = new CreateEmployeeRequest("Sakthisri");

        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);

        EmployeeResponse response = employeeService.createEmployee(request);

        assertThat(response).isNotNull();
        assertThat(response.getEmployeeId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Sakthisri");
        assertThat(response.getCasualBalance()).isEqualTo(12);
        assertThat(response.getSickBalance()).isEqualTo(10);

        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    @DisplayName("Should return employee details by ID")
    void testGetEmployeeById_Success() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        EmployeeResponse response = employeeService.getEmployeeById(1L);

        assertThat(response).isNotNull();
        assertThat(response.getEmployeeId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Sakthisri");
        assertThat(response.getCasualBalance()).isEqualTo(12);
        assertThat(response.getSickBalance()).isEqualTo(10);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when employee does not exist")
    void testGetEmployeeById_NotFound() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getEmployeeById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Employee not found with id: 99");
    }

    @Test
    @DisplayName("Should return employee leave balances")
    void testGetEmployeeBalance_Success() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        LeaveBalanceResponse response = employeeService.getEmployeeBalance(1L);

        assertThat(response).isNotNull();
        assertThat(response.getEmployeeId()).isEqualTo(1L);
        assertThat(response.getCasualBalance()).isEqualTo(12);
        assertThat(response.getSickBalance()).isEqualTo(10);
    }
}
