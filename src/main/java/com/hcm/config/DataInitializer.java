package com.hcm.config;

import com.hcm.entity.Employee;
import com.hcm.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private EmployeeService employeeService;

    @Override
    public void run(String... args) throws Exception {
        // Check if data already exists
        if (employeeService.getAllActiveEmployees().isEmpty()) {
            initializeData();
        }
    }

    private void initializeData() {
        // Create CEO
        Employee ceo = new Employee();
        ceo.setFirstName("John");
        ceo.setLastName("Smith");
        ceo.setEmail("john.smith@company.com");
        ceo.setJobTitle("CEO");
        ceo.setDepartment("Executive");
        ceo.setRole(Employee.Role.ADMIN);
        ceo.setHireDate(LocalDate.of(2020, 1, 1));
        ceo.setSalary(200000.0);
        ceo.setPassword("password123");
        ceo = employeeService.createNewEmployee(ceo);

        // Create HR Manager
        Employee hrManager = new Employee();
        hrManager.setFirstName("Sarah");
        hrManager.setLastName("Johnson");
        hrManager.setEmail("sarah.johnson@company.com");
        hrManager.setJobTitle("HR Manager");
        hrManager.setDepartment("Human Resources");
        hrManager.setRole(Employee.Role.HR);
        hrManager.setManager(ceo);
        hrManager.setHireDate(LocalDate.of(2020, 2, 1));
        hrManager.setSalary(80000.0);
        hrManager.setPassword("password123");
        hrManager = employeeService.createNewEmployee(hrManager);

        // Create IT Manager
        Employee itManager = new Employee();
        itManager.setFirstName("Mike");
        itManager.setLastName("Davis");
        itManager.setEmail("mike.davis@company.com");
        itManager.setJobTitle("IT Manager");
        itManager.setDepartment("Information Technology");
        itManager.setRole(Employee.Role.MANAGER);
        itManager.setManager(ceo);
        itManager.setHireDate(LocalDate.of(2020, 3, 1));
        itManager.setSalary(90000.0);
        itManager.setPassword("password123");
        itManager = employeeService.createNewEmployee(itManager);

        // Create Software Developer
        Employee developer = new Employee();
        developer.setFirstName("Alice");
        developer.setLastName("Brown");
        developer.setEmail("alice.brown@company.com");
        developer.setJobTitle("Software Developer");
        developer.setDepartment("Information Technology");
        developer.setRole(Employee.Role.EMPLOYEE);
        developer.setManager(itManager);
        developer.setHireDate(LocalDate.of(2021, 1, 15));
        developer.setSalary(70000.0);
        developer.setPassword("password123");
        developer = employeeService.createNewEmployee(developer);

        // Create Marketing Manager
        Employee marketingManager = new Employee();
        marketingManager.setFirstName("Robert");
        marketingManager.setLastName("Wilson");
        marketingManager.setEmail("robert.wilson@company.com");
        marketingManager.setJobTitle("Marketing Manager");
        marketingManager.setDepartment("Marketing");
        marketingManager.setRole(Employee.Role.MANAGER);
        marketingManager.setManager(ceo);
        marketingManager.setHireDate(LocalDate.of(2020, 4, 1));
        marketingManager.setSalary(75000.0);
        marketingManager.setPassword("password123");
        marketingManager = employeeService.createNewEmployee(marketingManager);

        System.out.println("Sample data initialized successfully!");
        System.out.println("Login credentials:");
        System.out.println("CEO: john.smith@company.com / password123");
        System.out.println("HR Manager: sarah.johnson@company.com / password123");
        System.out.println("IT Manager: mike.davis@company.com / password123");
        System.out.println("Developer: alice.brown@company.com / password123");
        System.out.println("Marketing Manager: robert.wilson@company.com / password123");
    }
}
