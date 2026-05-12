package com.salarymgmt.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeTest {

    @Test
    void shouldCreateEmployeeWithAllFields() {
        Employee employee = new Employee();
        employee.setFirstName("John");
        employee.setLastName("Doe");
        employee.setEmail("john.doe@company.com");
        employee.setJobTitle("Software Engineer");
        employee.setDepartment("Engineering");
        employee.setCountry("USA");
        employee.setSalary(75000.0);

        assertEquals("John", employee.getFirstName());
        assertEquals("Doe", employee.getLastName());
        assertEquals("john.doe@company.com", employee.getEmail());
        assertEquals("Software Engineer", employee.getJobTitle());
        assertEquals("Engineering", employee.getDepartment());
        assertEquals("USA", employee.getCountry());
        assertEquals(75000.0, employee.getSalary());
    }

    @Test
    void shouldSetTimestampsOnCreate() {
        Employee employee = new Employee();
        employee.setFirstName("Jane");
        employee.setLastName("Smith");
        employee.setEmail("jane.smith@company.com");
        employee.setJobTitle("Manager");
        employee.setDepartment("Sales");
        employee.setCountry("UK");
        employee.setSalary(90000.0);

        employee.onCreate();

        assertNotNull(employee.getCreatedAt());
        assertNotNull(employee.getUpdatedAt());
    }

    @Test
    void shouldSetUpdatedAtOnUpdate() {
        Employee employee = new Employee();
        employee.setFirstName("Jane");
        employee.setLastName("Smith");
        employee.setEmail("jane.smith@company.com");
        employee.setJobTitle("Manager");
        employee.setDepartment("Sales");
        employee.setCountry("UK");
        employee.setSalary(90000.0);
        employee.onCreate();

        LocalDateTime originalUpdatedAt = employee.getUpdatedAt();

        employee.onUpdate();
        assertTrue(employee.getUpdatedAt().isAfter(originalUpdatedAt)
                || employee.getUpdatedAt().equals(originalUpdatedAt));
    }

    @Test
    void shouldEqualBasedOnId() {
        Employee e1 = new Employee();
        e1.setId(1L);

        Employee e2 = new Employee();
        e2.setId(1L);

        Employee e3 = new Employee();
        e3.setId(2L);

        assertEquals(e1, e2);
        assertNotEquals(e1, e3);
    }
}
