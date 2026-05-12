package com.salarymgmt.service;

import com.salarymgmt.dto.CountrySalaryStats;
import com.salarymgmt.dto.DepartmentStats;
import com.salarymgmt.dto.GlobalSalaryStats;
import com.salarymgmt.dto.JobTitleSalaryStats;
import com.salarymgmt.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class InsightsService {

    private final EmployeeRepository employeeRepository;

    public InsightsService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public List<CountrySalaryStats> getSalaryStatsByCountry() {
        List<Object[]> results = employeeRepository.getSalaryStatsByCountry();
        return results.stream()
                .map(row -> new CountrySalaryStats(
                        (String) row[0],
                        (Long) row[1],
                        (Double) row[2],
                        (Double) row[3],
                        Math.round((Double) row[4] * 100.0) / 100.0
                ))
                .toList();
    }

    public List<JobTitleSalaryStats> getAverageSalaryByCountryAndJobTitle(String country) {
        List<Object[]> results;
        if (country != null && !country.isBlank()) {
            results = employeeRepository.getAverageSalaryByJobTitleForCountry(country);
        } else {
            results = employeeRepository.getAverageSalaryByCountryAndJobTitle();
        }
        return results.stream()
                .map(row -> new JobTitleSalaryStats(
                        (String) row[0],
                        (String) row[1],
                        Math.round((Double) row[2] * 100.0) / 100.0
                ))
                .toList();
    }

    public List<DepartmentStats> getDepartmentStats() {
        List<Object[]> results = employeeRepository.getDepartmentStats();
        return results.stream()
                .map(row -> new DepartmentStats(
                        (String) row[0],
                        (Long) row[1],
                        Math.round((Double) row[2] * 100.0) / 100.0
                ))
                .toList();
    }

    public GlobalSalaryStats getGlobalSalaryStats() {
        List<Object[]> results = employeeRepository.getGlobalSalaryStats();
        if (results.isEmpty()) {
            return new GlobalSalaryStats(0, 0, 0, 0);
        }
        Object[] row = results.getFirst();
        return new GlobalSalaryStats(
                ((Number) row[0]).doubleValue(),
                ((Number) row[1]).doubleValue(),
                Math.round(((Number) row[2]).doubleValue() * 100.0) / 100.0,
                ((Number) row[3]).longValue()
        );
    }
}
