package com.salarymgmt.service;

import com.salarymgmt.dto.CountrySalaryStats;
import com.salarymgmt.dto.DepartmentStats;
import com.salarymgmt.dto.GlobalSalaryStats;
import com.salarymgmt.dto.JobTitleSalaryStats;
import com.salarymgmt.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class InsightsServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    private InsightsService insightsService;

    @BeforeEach
    void setUp() {
        insightsService = new InsightsService(employeeRepository);
    }

    @Test
    void shouldReturnGlobalStats() {
        given(employeeRepository.getGlobalSalaryStats())
                .willReturn(List.<Object[]>of(new Object[]{30000.0, 200000.0, 85000.0, 100L}));

        GlobalSalaryStats stats = insightsService.getGlobalSalaryStats();

        assertEquals(30000.0, stats.getMinSalary());
        assertEquals(200000.0, stats.getMaxSalary());
        assertEquals(85000.0, stats.getAverageSalary());
        assertEquals(100, stats.getTotalEmployees());
    }

    @Test
    void shouldReturnSalaryStatsByCountry() {
        given(employeeRepository.getSalaryStatsByCountry())
                .willReturn(List.of(
                        new Object[]{"USA", 50L, 30000.0, 200000.0, 85000.0},
                        new Object[]{"India", 30L, 20000.0, 150000.0, 65000.0}
                ));

        List<CountrySalaryStats> stats = insightsService.getSalaryStatsByCountry();

        assertEquals(2, stats.size());
        assertEquals("USA", stats.get(0).getCountry());
        assertEquals(50, stats.get(0).getEmployeeCount());
        assertEquals(85000.0, stats.get(0).getAverageSalary());
    }

    @Test
    void shouldReturnAverageSalaryByCountryAndJobTitle() {
        given(employeeRepository.getAverageSalaryByCountryAndJobTitle())
                .willReturn(List.<Object[]>of(
                        new Object[]{"USA", "Software Engineer", 95000.0}
                ));

        List<JobTitleSalaryStats> stats = insightsService.getAverageSalaryByCountryAndJobTitle(null);

        assertEquals(1, stats.size());
        assertEquals("USA", stats.get(0).getCountry());
        assertEquals("Software Engineer", stats.get(0).getJobTitle());
    }

    @Test
    void shouldReturnAverageSalaryFilteredByCountry() {
        given(employeeRepository.getAverageSalaryByJobTitleForCountry("USA"))
                .willReturn(List.of(
                        new Object[]{"USA", "Software Engineer", 95000.0},
                        new Object[]{"USA", "Manager", 120000.0}
                ));

        List<JobTitleSalaryStats> stats = insightsService.getAverageSalaryByCountryAndJobTitle("USA");

        assertEquals(2, stats.size());
    }

    @Test
    void shouldReturnDepartmentStats() {
        given(employeeRepository.getDepartmentStats())
                .willReturn(List.<Object[]>of(
                        new Object[]{"Engineering", 30L, 95000.0}
                ));

        List<DepartmentStats> stats = insightsService.getDepartmentStats();

        assertEquals(1, stats.size());
        assertEquals("Engineering", stats.get(0).getDepartment());
        assertEquals(30, stats.get(0).getHeadCount());
    }
}
