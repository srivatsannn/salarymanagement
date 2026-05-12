package com.salarymgmt.controller;

import com.salarymgmt.dto.CountrySalaryStats;
import com.salarymgmt.dto.DepartmentStats;
import com.salarymgmt.dto.GlobalSalaryStats;
import com.salarymgmt.dto.JobTitleSalaryStats;
import com.salarymgmt.service.InsightsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InsightsController.class)
class InsightsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InsightsService insightsService;

    @Test
    void shouldReturnGlobalStats() throws Exception {
        given(insightsService.getGlobalSalaryStats())
                .willReturn(new GlobalSalaryStats(30000.0, 200000.0, 75000.0, 100));

        mockMvc.perform(get("/api/v1/insights/global"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.minSalary").value(30000.0))
                .andExpect(jsonPath("$.maxSalary").value(200000.0))
                .andExpect(jsonPath("$.averageSalary").value(75000.0))
                .andExpect(jsonPath("$.totalEmployees").value(100));
    }

    @Test
    void shouldReturnSalaryStatsByCountry() throws Exception {
        List<CountrySalaryStats> stats = List.of(
                new CountrySalaryStats("USA", 50, 30000.0, 200000.0, 85000.0)
        );
        given(insightsService.getSalaryStatsByCountry()).willReturn(stats);

        mockMvc.perform(get("/api/v1/insights/salaries-by-country"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].country").value("USA"))
                .andExpect(jsonPath("$[0].employeeCount").value(50))
                .andExpect(jsonPath("$[0].averageSalary").value(85000.0));
    }

    @Test
    void shouldReturnAverageSalaryByCountryAndJobTitle() throws Exception {
        List<JobTitleSalaryStats> stats = List.of(
                new JobTitleSalaryStats("USA", "Software Engineer", 95000.0)
        );
        given(insightsService.getAverageSalaryByCountryAndJobTitle(null)).willReturn(stats);

        mockMvc.perform(get("/api/v1/insights/average-salary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].country").value("USA"))
                .andExpect(jsonPath("$[0].jobTitle").value("Software Engineer"))
                .andExpect(jsonPath("$[0].averageSalary").value(95000.0));
    }

    @Test
    void shouldReturnAverageSalaryFilteredByCountry() throws Exception {
        List<JobTitleSalaryStats> stats = List.of(
                new JobTitleSalaryStats("USA", "Software Engineer", 95000.0),
                new JobTitleSalaryStats("USA", "Manager", 120000.0)
        );
        given(insightsService.getAverageSalaryByCountryAndJobTitle("USA")).willReturn(stats);

        mockMvc.perform(get("/api/v1/insights/average-salary?country=USA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void shouldReturnDepartmentStats() throws Exception {
        List<DepartmentStats> stats = List.of(
                new DepartmentStats("Engineering", 30, 95000.0)
        );
        given(insightsService.getDepartmentStats()).willReturn(stats);

        mockMvc.perform(get("/api/v1/insights/departments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].department").value("Engineering"))
                .andExpect(jsonPath("$[0].headCount").value(30))
                .andExpect(jsonPath("$[0].averageSalary").value(95000.0));
    }
}
