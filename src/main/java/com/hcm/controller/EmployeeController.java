 package com.hcm.controller;

import com.hcm.entity.Employee;
import com.hcm.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/employees")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @GetMapping
    public String listEmployees(@RequestParam(required = false) String search,
                               @RequestParam(required = false) String department,
                               Model model) {
        List<Employee> employees;
        
        if (search != null && !search.trim().isEmpty()) {
            employees = employeeService.searchEmployees(search);
            model.addAttribute("search", search);
        } else if (department != null && !department.trim().isEmpty()) {
            employees = employeeService.getEmployeesByDepartment(department);
            model.addAttribute("selectedDepartment", department);
        } else {
            employees = employeeService.getAllActiveEmployees();
        }
        
        model.addAttribute("employees", employees);
        model.addAttribute("departments", employeeService.getAllDepartments());
        return "employees/list";
    }

    @GetMapping("/new")
    public String showNewEmployeeForm(Model model) {
        model.addAttribute("employee", new Employee());
        model.addAttribute("allEmployees", employeeService.getAllActiveEmployees());
        model.addAttribute("departments", employeeService.getAllDepartments());
        return "employees/form";
    }

    @PostMapping
    public String saveEmployee(@Valid @ModelAttribute Employee employee,
                              BindingResult bindingResult,
                              RedirectAttributes redirectAttributes,
                              Model model) {
        
        if (bindingResult.hasErrors()) {
            model.addAttribute("allEmployees", employeeService.getAllActiveEmployees());
            model.addAttribute("departments", employeeService.getAllDepartments());
            return "employees/form";
        }

        if (employee.getId() == null && employeeService.emailExists(employee.getEmail())) {
            bindingResult.rejectValue("email", "error.employee", "Email already exists");
            model.addAttribute("allEmployees", employeeService.getAllActiveEmployees());
            model.addAttribute("departments", employeeService.getAllDepartments());
            return "employees/form";
        }

        try {
            if (employee.getId() == null) {
                employeeService.createNewEmployee(employee);
                redirectAttributes.addFlashAttribute("successMessage", "Employee created successfully!");
            } else {
                employeeService.saveEmployee(employee);
                redirectAttributes.addFlashAttribute("successMessage", "Employee updated successfully!");
            }
            return "redirect:/employees";
        } catch (Exception e) {
            bindingResult.rejectValue("email", "error.employee", "Error saving employee: " + e.getMessage());
            model.addAttribute("allEmployees", employeeService.getAllActiveEmployees());
            model.addAttribute("departments", employeeService.getAllDepartments());
            return "employees/form";
        }
    }

    @GetMapping("/{id}")
    public String viewEmployee(@PathVariable Long id, Model model) {
        Optional<Employee> employee = employeeService.getEmployeeById(id);
        if (employee.isPresent()) {
            model.addAttribute("employee", employee.get());
            return "employees/view";
        }
        return "redirect:/employees";
    }

    @GetMapping("/{id}/edit")
    public String showEditEmployeeForm(@PathVariable Long id, Model model) {
        Optional<Employee> employee = employeeService.getEmployeeById(id);
        if (employee.isPresent()) {
            model.addAttribute("employee", employee.get());
            model.addAttribute("allEmployees", employeeService.getAllActiveEmployees());
            model.addAttribute("departments", employeeService.getAllDepartments());
            return "employees/form";
        }
        return "redirect:/employees";
    }

    @PostMapping("/{id}/delete")
    public String deleteEmployee(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        employeeService.deleteEmployee(id);
        redirectAttributes.addFlashAttribute("successMessage", "Employee deactivated successfully!");
        return "redirect:/employees";
    }
}
