package com.salarymgmt.seed;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ResourceLoader;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@SpringBootTest
class EmployeeSeederTest {

    @Autowired
    private ResourceLoader resourceLoader;

    @Test
    void shouldLoadNameFiles() {
        assertDoesNotThrow(() -> {
            var resource = resourceLoader.getResource("classpath:data/first_names.txt");
            org.junit.jupiter.api.Assertions.assertTrue(resource.exists(), "first_names.txt should exist");
        });

        assertDoesNotThrow(() -> {
            var resource = resourceLoader.getResource("classpath:data/last_names.txt");
            org.junit.jupiter.api.Assertions.assertTrue(resource.exists(), "last_names.txt should exist");
        });
    }
}
