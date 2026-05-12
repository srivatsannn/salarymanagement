package com.salarymgmt.dto;

public class DepartmentStats {

    private String department;
    private long headCount;
    private double averageSalary;

    public DepartmentStats() {}

    public DepartmentStats(String department, long headCount, double averageSalary) {
        this.department = department;
        this.headCount = headCount;
        this.averageSalary = averageSalary;
    }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public long getHeadCount() { return headCount; }
    public void setHeadCount(long headCount) { this.headCount = headCount; }

    public double getAverageSalary() { return averageSalary; }
    public void setAverageSalary(double averageSalary) { this.averageSalary = averageSalary; }
}
