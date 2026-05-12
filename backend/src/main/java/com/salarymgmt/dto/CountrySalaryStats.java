package com.salarymgmt.dto;

public class CountrySalaryStats {

    private String country;
    private long employeeCount;
    private double minSalary;
    private double maxSalary;
    private double averageSalary;

    public CountrySalaryStats() {}

    public CountrySalaryStats(String country, long employeeCount, double minSalary, double maxSalary, double averageSalary) {
        this.country = country;
        this.employeeCount = employeeCount;
        this.minSalary = minSalary;
        this.maxSalary = maxSalary;
        this.averageSalary = averageSalary;
    }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public long getEmployeeCount() { return employeeCount; }
    public void setEmployeeCount(long employeeCount) { this.employeeCount = employeeCount; }

    public double getMinSalary() { return minSalary; }
    public void setMinSalary(double minSalary) { this.minSalary = minSalary; }

    public double getMaxSalary() { return maxSalary; }
    public void setMaxSalary(double maxSalary) { this.maxSalary = maxSalary; }

    public double getAverageSalary() { return averageSalary; }
    public void setAverageSalary(double averageSalary) { this.averageSalary = averageSalary; }
}
