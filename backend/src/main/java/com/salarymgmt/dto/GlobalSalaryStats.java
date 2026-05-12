package com.salarymgmt.dto;

public class GlobalSalaryStats {

    private double minSalary;
    private double maxSalary;
    private double averageSalary;
    private long totalEmployees;

    public GlobalSalaryStats() {}

    public GlobalSalaryStats(double minSalary, double maxSalary, double averageSalary, long totalEmployees) {
        this.minSalary = minSalary;
        this.maxSalary = maxSalary;
        this.averageSalary = averageSalary;
        this.totalEmployees = totalEmployees;
    }

    public double getMinSalary() { return minSalary; }
    public void setMinSalary(double minSalary) { this.minSalary = minSalary; }

    public double getMaxSalary() { return maxSalary; }
    public void setMaxSalary(double maxSalary) { this.maxSalary = maxSalary; }

    public double getAverageSalary() { return averageSalary; }
    public void setAverageSalary(double averageSalary) { this.averageSalary = averageSalary; }

    public long getTotalEmployees() { return totalEmployees; }
    public void setTotalEmployees(long totalEmployees) { this.totalEmployees = totalEmployees; }
}
