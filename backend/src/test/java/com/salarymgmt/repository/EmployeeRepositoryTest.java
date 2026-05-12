package com.salarymgmt.repository;

import com.salarymgmt.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    private Employee employee;

    @BeforeEach
    void setUp() {
        employeeRepository.deleteAll();

        employee = new Employee();
        employee.setFirstName("John");
        employee.setLastName("Doe");
        employee.setEmail("john.doe@company.com");
        employee.setJobTitle("Software Engineer");
        employee.setDepartment("Engineering");
        employee.setCountry("USA");
        employee.setSalary(75000.0);
    }

    @Test
    void shouldSaveEmployee() {
        Employee saved = employeeRepository.save(employee);

        assertNotNull(saved.getId());
        assertEquals("John", saved.getFirstName());
        assertEquals("john.doe@company.com", saved.getEmail());
    }

    @Test
    void shouldFindEmployeeById() {
        Employee saved = employeeRepository.save(employee);
        Optional<Employee> found = employeeRepository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals(saved.getId(), found.get().getId());
    }

    @Test
    void shouldUpdateEmployee() {
        Employee saved = employeeRepository.save(employee);
        saved.setSalary(80000.0);
        Employee updated = employeeRepository.save(saved);

        assertEquals(80000.0, updated.getSalary());
    }

    @Test
    void shouldDeleteEmployee() {
        Employee saved = employeeRepository.save(employee);
        employeeRepository.deleteById(saved.getId());

        assertFalse(employeeRepository.findById(saved.getId()).isPresent());
    }

    @Test
    void shouldFindAllEmployees() {
        employeeRepository.save(employee);

        Employee another = new Employee();
        another.setFirstName("Jane");
        another.setLastName("Smith");
        another.setEmail("jane.smith@company.com");
        another.setJobTitle("Manager");
        another.setDepartment("Sales");
        another.setCountry("UK");
        another.setSalary(90000.0);
        employeeRepository.save(another);

        List<Employee> all = employeeRepository.findAll();
        assertEquals(2, all.size());
    }

    @Test
    void shouldSearchByKeyword() {
        employeeRepository.save(employee);

        Page<Employee> results = employeeRepository.search("John", PageRequest.of(0, 10));
        assertEquals(1, results.getTotalElements());
    }

    @Test
    void shouldFilterByCountry() {
        employeeRepository.save(employee);

        Page<Employee> results = employeeRepository.findByCountry("USA", PageRequest.of(0, 10));
        assertEquals(1, results.getTotalElements());

        Page<Employee> noResults = employeeRepository.findByCountry("India", PageRequest.of(0, 10));
        assertEquals(0, noResults.getTotalElements());
    }

    @Test
    void shouldFilterByJobTitle() {
        employeeRepository.save(employee);

        Page<Employee> results = employeeRepository.findByJobTitle("Software Engineer", PageRequest.of(0, 10));
        assertEquals(1, results.getTotalElements());
    }
}
