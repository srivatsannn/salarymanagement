package com.salarymgmt.seed;

import com.salarymgmt.model.Employee;
import com.salarymgmt.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.random.RandomGenerator;
import java.util.stream.Collectors;

@Component
public class EmployeeSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(EmployeeSeeder.class);

    private static final int TARGET_COUNT = 10_000;
    private static final int BATCH_SIZE = 500;

    private static final RandomGenerator RANDOM = RandomGenerator.of("Xoshiro256PlusPlus");

    private static final List<String> JOB_TITLES = List.of(
            "Software Engineer", "Senior Software Engineer", "Manager", "Director",
            "Analyst", "Sales Representative", "HR Coordinator", "Accountant",
            "Marketing Specialist", "Product Manager", "QA Engineer", "DevOps Engineer",
            "Data Scientist", "Designer", "Customer Support", "Legal Counsel",
            "Operations Manager", "Business Analyst", "Research Scientist", "VP"
    );

    private static final Map<String, Double> COUNTRY_WEIGHTS = new LinkedHashMap<>();
    static {
        COUNTRY_WEIGHTS.put("USA", 0.30);
        COUNTRY_WEIGHTS.put("India", 0.20);
        COUNTRY_WEIGHTS.put("UK", 0.15);
        COUNTRY_WEIGHTS.put("Canada", 0.12);
        COUNTRY_WEIGHTS.put("Germany", 0.08);
        COUNTRY_WEIGHTS.put("Australia", 0.07);
        COUNTRY_WEIGHTS.put("France", 0.04);
        COUNTRY_WEIGHTS.put("Japan", 0.02);
        COUNTRY_WEIGHTS.put("Brazil", 0.01);
        COUNTRY_WEIGHTS.put("Singapore", 0.01);
    }

    private static final Map<String, Double> DEPARTMENT_WEIGHTS = new LinkedHashMap<>();
    static {
        DEPARTMENT_WEIGHTS.put("Engineering", 0.25);
        DEPARTMENT_WEIGHTS.put("Sales", 0.18);
        DEPARTMENT_WEIGHTS.put("Marketing", 0.12);
        DEPARTMENT_WEIGHTS.put("HR", 0.08);
        DEPARTMENT_WEIGHTS.put("Finance", 0.12);
        DEPARTMENT_WEIGHTS.put("Operations", 0.15);
        DEPARTMENT_WEIGHTS.put("Legal", 0.05);
        DEPARTMENT_WEIGHTS.put("R&D", 0.05);
    }

    private static final Map<String, List<Double>> JOB_TITLE_SALARY_RANGES = new LinkedHashMap<>();
    static {
        JOB_TITLE_SALARY_RANGES.put("Software Engineer", List.of(60000.0, 150000.0));
        JOB_TITLE_SALARY_RANGES.put("Senior Software Engineer", List.of(100000.0, 200000.0));
        JOB_TITLE_SALARY_RANGES.put("Manager", List.of(70000.0, 160000.0));
        JOB_TITLE_SALARY_RANGES.put("Director", List.of(120000.0, 250000.0));
        JOB_TITLE_SALARY_RANGES.put("Analyst", List.of(45000.0, 90000.0));
        JOB_TITLE_SALARY_RANGES.put("Sales Representative", List.of(40000.0, 120000.0));
        JOB_TITLE_SALARY_RANGES.put("HR Coordinator", List.of(35000.0, 75000.0));
        JOB_TITLE_SALARY_RANGES.put("Accountant", List.of(45000.0, 95000.0));
        JOB_TITLE_SALARY_RANGES.put("Marketing Specialist", List.of(45000.0, 100000.0));
        JOB_TITLE_SALARY_RANGES.put("Product Manager", List.of(90000.0, 180000.0));
        JOB_TITLE_SALARY_RANGES.put("QA Engineer", List.of(50000.0, 110000.0));
        JOB_TITLE_SALARY_RANGES.put("DevOps Engineer", List.of(80000.0, 170000.0));
        JOB_TITLE_SALARY_RANGES.put("Data Scientist", List.of(80000.0, 180000.0));
        JOB_TITLE_SALARY_RANGES.put("Designer", List.of(50000.0, 120000.0));
        JOB_TITLE_SALARY_RANGES.put("Customer Support", List.of(30000.0, 60000.0));
        JOB_TITLE_SALARY_RANGES.put("Legal Counsel", List.of(100000.0, 220000.0));
        JOB_TITLE_SALARY_RANGES.put("Operations Manager", List.of(60000.0, 140000.0));
        JOB_TITLE_SALARY_RANGES.put("Business Analyst", List.of(50000.0, 100000.0));
        JOB_TITLE_SALARY_RANGES.put("Research Scientist", List.of(70000.0, 160000.0));
        JOB_TITLE_SALARY_RANGES.put("VP", List.of(180000.0, 350000.0));
    }

    private final EmployeeRepository employeeRepository;
    private final ResourceLoader resourceLoader;

    @Value("${app.seed.enabled:true}")
    private boolean seedEnabled;

    public EmployeeSeeder(EmployeeRepository employeeRepository, ResourceLoader resourceLoader) {
        this.employeeRepository = employeeRepository;
        this.resourceLoader = resourceLoader;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (!seedEnabled) {
            log.info("Seeding disabled, skipping...");
            return;
        }

        if (employeeRepository.count() >= TARGET_COUNT) {
            log.info("Database already has {} or more employees, skipping seed.", TARGET_COUNT);
            return;
        }

        log.info("Starting seed of {} employees...", TARGET_COUNT);

        List<String> firstNames = loadNames("classpath:data/first_names.txt");
        List<String> lastNames = loadNames("classpath:data/last_names.txt");

        if (firstNames.isEmpty() || lastNames.isEmpty()) {
            log.warn("Name files empty, using defaults");
            firstNames = List.of("John", "Jane", "Alex");
            lastNames = List.of("Doe", "Smith", "Jones");
        }

        List<Employee> batch = new ArrayList<>(BATCH_SIZE);
        Set<String> usedEmails = new HashSet<>();

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < TARGET_COUNT; i++) {
            String firstName = pickWeighted(firstNames, null);
            String lastName = pickWeighted(lastNames, null);
            String email = generateUniqueEmail(firstName, lastName, usedEmails);
            String jobTitle = pickUniform(JOB_TITLES);
            String department = pickWeighted(DEPARTMENT_WEIGHTS);
            String country = pickWeighted(COUNTRY_WEIGHTS);
            double salary = generateSalary(jobTitle);

            Employee employee = new Employee();
            employee.setFirstName(firstName);
            employee.setLastName(lastName);
            employee.setEmail(email);
            employee.setJobTitle(jobTitle);
            employee.setDepartment(department);
            employee.setCountry(country);
            employee.setSalary(salary);

            batch.add(employee);

            if (batch.size() >= BATCH_SIZE) {
                employeeRepository.saveAll(batch);
                employeeRepository.flush();
                batch.clear();
            }
        }

        if (!batch.isEmpty()) {
            employeeRepository.saveAll(batch);
            employeeRepository.flush();
        }

        long elapsed = System.currentTimeMillis() - startTime;
        log.info("Seeded {} employees in {} ms", TARGET_COUNT, elapsed);
    }

    private List<String> loadNames(String path) throws Exception {
        Resource resource = resourceLoader.getResource(path);
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            return reader.lines()
                    .map(String::trim)
                    .filter(line -> !line.isBlank())
                    .collect(Collectors.toList());
        }
    }

    private String generateUniqueEmail(String firstName, String lastName, Set<String> usedEmails) {
        String base = (firstName + "." + lastName).toLowerCase().replaceAll("[^a-z.]", "");
        String email = base + "@company.com";
        int suffix = 1;
        while (usedEmails.contains(email)) {
            email = base + suffix + "@company.com";
            suffix++;
        }
        usedEmails.add(email);
        return email;
    }

    private String pickUniform(List<String> items) {
        return items.get(RANDOM.nextInt(items.size()));
    }

    private String pickWeighted(Map<String, Double> weights) {
        double r = RANDOM.nextDouble();
        double cumulative = 0.0;
        for (var entry : weights.entrySet()) {
            cumulative += entry.getValue();
            if (r <= cumulative) {
                return entry.getKey();
            }
        }
        return weights.keySet().iterator().next();
    }

    private String pickWeighted(List<String> items, Void unused) {
        return items.get(RANDOM.nextInt(items.size()));
    }

    private double generateSalary(String jobTitle) {
        List<Double> range = JOB_TITLE_SALARY_RANGES.get(jobTitle);
        if (range == null) return 50000.0;
        double min = range.get(0);
        double max = range.get(1);
        return Math.round((min + RANDOM.nextDouble() * (max - min)) * 100.0) / 100.0;
    }
}
