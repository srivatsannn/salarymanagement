package com.salarymgmt.dto;

public class JobTitleSalaryStats {

    private String country;
    private String jobTitle;
    private double averageSalary;

    public JobTitleSalaryStats() {}

    public JobTitleSalaryStats(String country, String jobTitle, double averageSalary) {
        this.country = country;
        this.jobTitle = jobTitle;
        this.averageSalary = averageSalary;
    }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public double getAverageSalary() { return averageSalary; }
    public void setAverageSalary(double averageSalary) { this.averageSalary = averageSalary; }
}
