
package com.example.employeeapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EmployeeRequest(

    @NotBlank(message = "Employee name is required")
    @Size(max = 150, message = "Name cannot exceed 150 characters")
    String name,

    @NotBlank(message = "Department is required")
    @Size(max = 150, message = "Department cannot exceed 150 characters")
    String department

) {}
