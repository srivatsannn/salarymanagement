package com.salarymgmt.repository;

import com.salarymgmt.model.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Page<Employee> findByCountry(String country, Pageable pageable);

    Page<Employee> findByJobTitle(String jobTitle, Pageable pageable);

    @Query("SELECT e FROM Employee e WHERE " +
           "LOWER(e.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(e.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(e.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(e.jobTitle) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(e.department) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(e.country) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Employee> search(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT e.country, COUNT(e), MIN(e.salary), MAX(e.salary), AVG(e.salary) " +
           "FROM Employee e GROUP BY e.country ORDER BY e.country")
    List<Object[]> getSalaryStatsByCountry();

    @Query("SELECT e.country, e.jobTitle, AVG(e.salary) " +
           "FROM Employee e GROUP BY e.country, e.jobTitle ORDER BY e.country, e.jobTitle")
    List<Object[]> getAverageSalaryByCountryAndJobTitle();

    @Query("SELECT e.country, e.jobTitle, AVG(e.salary) " +
           "FROM Employee e WHERE e.country = :country " +
           "GROUP BY e.country, e.jobTitle ORDER BY e.jobTitle")
    List<Object[]> getAverageSalaryByJobTitleForCountry(@Param("country") String country);

    @Query("SELECT e.department, COUNT(e), AVG(e.salary) " +
           "FROM Employee e GROUP BY e.department ORDER BY e.department")
    List<Object[]> getDepartmentStats();

    @Query("SELECT MIN(e.salary), MAX(e.salary), AVG(e.salary), COUNT(e) FROM Employee e")
    List<Object[]> getGlobalSalaryStats();
}
