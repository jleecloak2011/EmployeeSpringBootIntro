
package com.example.employeeapi.service;

import com.example.employeeapi.dto.EmployeeRequest;
import com.example.employeeapi.dto.EmployeeResponse;
import com.example.employeeapi.model.Employee;
import com.example.employeeapi.repository.EmployeeRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public List<EmployeeResponse> getEmployees() {
        return employeeRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Optional<EmployeeResponse> getEmployeeById(Integer id) {
        return employeeRepository.findById(id)
                .map(this::toResponse);
    }

    public EmployeeResponse createEmployee(EmployeeRequest request) {

        Employee employee = new Employee(
                request.name(),
                request.department()
        );

        Employee savedEmployee = employeeRepository.save(employee);

        return toResponse(savedEmployee);
    }

    public Optional<EmployeeResponse> updateEmployee(
            Integer id,
            EmployeeRequest request) {

        return employeeRepository.findById(id)
                .map(employee -> {

                    employee.setName(request.name());
                    employee.setDepartment(request.department());

                    Employee savedEmployee =
                            employeeRepository.save(employee);

                    return toResponse(savedEmployee);
                });
    }

    public boolean deleteEmployee(Integer id) {

        if (!employeeRepository.existsById(id)) {
            return false;
        }

        employeeRepository.deleteById(id);

        return true;
    }

    private EmployeeResponse toResponse(Employee employee) {

        return new EmployeeResponse(
                employee.getId(),
                employee.getName(),
                employee.getDepartment()
        );
    }
}
