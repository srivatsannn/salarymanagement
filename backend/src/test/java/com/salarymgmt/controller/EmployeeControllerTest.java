package com.salarymgmt.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.salarymgmt.dto.EmployeeRequest;
import com.salarymgmt.dto.EmployeeResponse;
import com.salarymgmt.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmployeeService employeeService;

    @Test
    void shouldCreateEmployee() throws Exception {
        EmployeeRequest request = new EmployeeRequest();
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setEmail("john.doe@company.com");
        request.setJobTitle("Software Engineer");
        request.setDepartment("Engineering");
        request.setCountry("USA");
        request.setSalary(75000.0);

        EmployeeResponse response = new EmployeeResponse();
        response.setId(1L);
        response.setFirstName("John");
        response.setLastName("Doe");
        response.setEmail("john.doe@company.com");
        response.setJobTitle("Software Engineer");
        response.setDepartment("Engineering");
        response.setCountry("USA");
        response.setSalary(75000.0);

        given(employeeService.createEmployee(any(EmployeeRequest.class))).willReturn(response);

        mockMvc.perform(post("/api/v1/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    void shouldGetEmployeeById() throws Exception {
        EmployeeResponse response = new EmployeeResponse();
        response.setId(1L);
        response.setFirstName("John");
        response.setLastName("Doe");

        given(employeeService.getEmployeeById(1L)).willReturn(response);

        mockMvc.perform(get("/api/v1/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    void shouldReturn404WhenEmployeeNotFound() throws Exception {
        given(employeeService.getEmployeeById(999L))
                .willThrow(new com.salarymgmt.exception.ResourceNotFoundException("Employee not found with id: 999"));

        mockMvc.perform(get("/api/v1/employees/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldListEmployeesWithPagination() throws Exception {
        EmployeeResponse response = new EmployeeResponse();
        response.setId(1L);
        response.setFirstName("John");
        response.setLastName("Doe");

        Page<EmployeeResponse> page = new PageImpl<>(List.of(response), PageRequest.of(0, 10), 1);
        given(employeeService.listEmployees(anyInt(), anyInt(), any(), any(), any())).willReturn(page);

        mockMvc.perform(get("/api/v1/employees")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void shouldUpdateEmployee() throws Exception {
        EmployeeRequest request = new EmployeeRequest();
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setEmail("john.doe@company.com");
        request.setJobTitle("Senior Software Engineer");
        request.setDepartment("Engineering");
        request.setCountry("USA");
        request.setSalary(95000.0);

        EmployeeResponse response = new EmployeeResponse();
        response.setId(1L);
        response.setJobTitle("Senior Software Engineer");
        response.setSalary(95000.0);

        given(employeeService.updateEmployee(eq(1L), any(EmployeeRequest.class))).willReturn(response);

        mockMvc.perform(put("/api/v1/employees/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobTitle").value("Senior Software Engineer"))
                .andExpect(jsonPath("$.salary").value(95000.0));
    }

    @Test
    void shouldDeleteEmployee() throws Exception {
        doNothing().when(employeeService).deleteEmployee(1L);

        mockMvc.perform(delete("/api/v1/employees/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturn400WhenSalaryIsNegative() throws Exception {
        EmployeeRequest request = new EmployeeRequest();
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setEmail("john.doe@company.com");
        request.setJobTitle("Software Engineer");
        request.setDepartment("Engineering");
        request.setCountry("USA");
        request.setSalary(-1000.0);

        mockMvc.perform(post("/api/v1/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenRequiredFieldsAreMissing() throws Exception {
        EmployeeRequest request = new EmployeeRequest();
        request.setFirstName("");

        mockMvc.perform(post("/api/v1/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
