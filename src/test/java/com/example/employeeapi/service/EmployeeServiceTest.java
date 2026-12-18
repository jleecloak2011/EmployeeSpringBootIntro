
package com.example.employeeapi.service;

import com.example.employeeapi.dto.EmployeeRequest;
import com.example.employeeapi.dto.EmployeeResponse;
import com.example.employeeapi.model.Employee;
import com.example.employeeapi.repository.EmployeeRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    private Employee employee;

    @BeforeEach
    void setUp() {
        employee = new Employee(
                205,
                "Michael",
                "Information Technology"
        );
    }

    @Test
    void getEmployeesReturnsEmployeeResponses() {

        when(employeeRepository.findAll())
                .thenReturn(List.of(employee));

        List<EmployeeResponse> result =
                employeeService.getEmployees();

        assertEquals(1, result.size());
        assertEquals(205, result.get(0).id());
        assertEquals("Michael", result.get(0).name());
        assertEquals(
                "Information Technology",
                result.get(0).department()
        );

        verify(employeeRepository).findAll();
    }

    @Test
    void getEmployeeByIdReturnsEmployeeWhenFound() {

        when(employeeRepository.findById(205))
                .thenReturn(Optional.of(employee));

        Optional<EmployeeResponse> result =
                employeeService.getEmployeeById(205);

        assertTrue(result.isPresent());
        assertEquals("Michael", result.get().name());

        verify(employeeRepository).findById(205);
    }

    @Test
    void getEmployeeByIdReturnsEmptyWhenMissing() {

        when(employeeRepository.findById(999))
                .thenReturn(Optional.empty());

        Optional<EmployeeResponse> result =
                employeeService.getEmployeeById(999);

        assertTrue(result.isEmpty());
    }

    @Test
    void createEmployeeSavesAndReturnsEmployee() {

        EmployeeRequest request = new EmployeeRequest(
                "Jennifer",
                "Finance"
        );

        Employee savedEmployee = new Employee(
                208,
                "Jennifer",
                "Finance"
        );

        when(employeeRepository.save(any(Employee.class)))
                .thenReturn(savedEmployee);

        EmployeeResponse result =
                employeeService.createEmployee(request);

        assertEquals(208, result.id());
        assertEquals("Jennifer", result.name());
        assertEquals("Finance", result.department());

        ArgumentCaptor<Employee> captor =
                ArgumentCaptor.forClass(Employee.class);

        verify(employeeRepository).save(captor.capture());

        Employee capturedEmployee = captor.getValue();

        assertNull(capturedEmployee.getId());
        assertEquals("Jennifer", capturedEmployee.getName());
        assertEquals("Finance", capturedEmployee.getDepartment());
    }

    @Test
    void updateEmployeeReturnsUpdatedEmployee() {

        EmployeeRequest request = new EmployeeRequest(
                "Michael Smith",
                "Software Engineering"
        );

        when(employeeRepository.findById(205))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.save(any(Employee.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Optional<EmployeeResponse> result =
                employeeService.updateEmployee(205, request);

        assertTrue(result.isPresent());
        assertEquals(205, result.get().id());
        assertEquals("Michael Smith", result.get().name());
        assertEquals(
                "Software Engineering",
                result.get().department()
        );

        verify(employeeRepository).save(employee);
    }

    @Test
    void updateEmployeeReturnsEmptyWhenMissing() {

        EmployeeRequest request = new EmployeeRequest(
                "Unknown",
                "Unknown"
        );

        when(employeeRepository.findById(999))
                .thenReturn(Optional.empty());

        Optional<EmployeeResponse> result =
                employeeService.updateEmployee(999, request);

        assertTrue(result.isEmpty());

        verify(employeeRepository, never())
                .save(any(Employee.class));
    }

    @Test
    void deleteEmployeeReturnsTrueWhenFound() {

        when(employeeRepository.existsById(205))
                .thenReturn(true);

        assertTrue(employeeService.deleteEmployee(205));

        verify(employeeRepository).deleteById(205);
    }

    @Test
    void deleteEmployeeReturnsFalseWhenMissing() {

        when(employeeRepository.existsById(999))
                .thenReturn(false);

        assertFalse(employeeService.deleteEmployee(999));

        verify(employeeRepository, never())
                .deleteById(anyInt());
    }
}
