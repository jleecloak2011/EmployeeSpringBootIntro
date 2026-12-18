
package com.example.employeeapi.controller;

import com.example.employeeapi.dto.EmployeeRequest;
import com.example.employeeapi.dto.EmployeeResponse;
import com.example.employeeapi.service.EmployeeService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    private EmployeeResponse employee;

    @BeforeEach
    void setUp() {

        employee = new EmployeeResponse(
            205,
            "Michael",
            "Information Technology"
        );
    }

    // TEST 1: GET ALL EMPLOYEES
    @Test
    void getEmployeesReturns200() throws Exception {

        when(employeeService.getEmployees())
            .thenReturn(List.of(employee));

        mockMvc.perform(get("/api/employees"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(205))
            .andExpect(jsonPath("$[0].name").value("Michael"))
            .andExpect(jsonPath("$[0].department")
                .value("Information Technology"));
    }

    // TEST 2: GET EXISTING EMPLOYEE
    @Test
    void getEmployeeByIdReturns200() throws Exception {

        when(employeeService.getEmployeeById(205))
            .thenReturn(Optional.of(employee));

        mockMvc.perform(get("/api/employees/205"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(205))
            .andExpect(jsonPath("$.name").value("Michael"));
    }

    // TEST 3: GET MISSING EMPLOYEE
    @Test
    void getEmployeeByIdReturns404() throws Exception {

        when(employeeService.getEmployeeById(999))
            .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/employees/999"))
            .andExpect(status().isNotFound());
    }

    // TEST 4: CREATE EMPLOYEE
    @Test
    void createEmployeeReturns201() throws Exception {

        when(employeeService.createEmployee(any(EmployeeRequest.class)))
            .thenReturn(employee);

        mockMvc.perform(post("/api/employees")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "name": "Michael",
                    "department": "Information Technology"
                }
                """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(205))
            .andExpect(jsonPath("$.name").value("Michael"));

        verify(employeeService).createEmployee(
            new EmployeeRequest(
                "Michael",
                "Information Technology"
            )
        );
    }

    // TEST 5: INVALID EMPLOYEE
    @Test
    void createInvalidEmployeeReturns400() throws Exception {

        mockMvc.perform(post("/api/employees")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "name": "",
                    "department": ""
                }
                """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors.name")
                .value("Employee name is required"))
            .andExpect(jsonPath("$.errors.department")
                .value("Department is required"));

        verify(employeeService, never())
            .createEmployee(any(EmployeeRequest.class));
    }

    // TEST 6: UPDATE EXISTING EMPLOYEE
    @Test
    void updateEmployeeReturns200() throws Exception {

        EmployeeResponse updated = new EmployeeResponse(
            205,
            "Michael",
            "Software Engineering"
        );

        when(employeeService.updateEmployee(
            eq(205),
            any(EmployeeRequest.class)
        )).thenReturn(Optional.of(updated));

        mockMvc.perform(put("/api/employees/205")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "name": "Michael",
                    "department": "Software Engineering"
                }
                """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.department")
                .value("Software Engineering"));

        verify(employeeService).updateEmployee(
            205,
            new EmployeeRequest(
                "Michael",
                "Software Engineering"
            )
        );
    }

    // TEST 7: UPDATE MISSING EMPLOYEE
    @Test
    void updateEmployeeReturns404() throws Exception {

        when(employeeService.updateEmployee(
            eq(999),
            any(EmployeeRequest.class)
        )).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/employees/999")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "name": "Unknown",
                    "department": "Unknown"
                }
                """))
            .andExpect(status().isNotFound());
    }

    // TEST 8: DELETE EXISTING EMPLOYEE
    @Test
    void deleteEmployeeReturns204() throws Exception {

        when(employeeService.deleteEmployee(205))
            .thenReturn(true);

        mockMvc.perform(delete("/api/employees/205"))
            .andExpect(status().isNoContent())
            .andExpect(content().string(""));
    }

    // TEST 9: DELETE MISSING EMPLOYEE
    @Test
    void deleteEmployeeReturns404() throws Exception {

        when(employeeService.deleteEmployee(999))
            .thenReturn(false);

        mockMvc.perform(delete("/api/employees/999"))
            .andExpect(status().isNotFound());
    }
}
