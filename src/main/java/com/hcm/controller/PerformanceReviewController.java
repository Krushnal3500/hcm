package com.hcm.controller;

import com.hcm.entity.Employee;
import com.hcm.entity.PerformanceReview;
import com.hcm.service.EmployeeService;
import com.hcm.service.PerformanceReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/performance-reviews")
public class PerformanceReviewController {

    @Autowired
    private PerformanceReviewService performanceReviewService;

    @Autowired
    private EmployeeService employeeService;

    @GetMapping
    public String listPerformanceReviews(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Optional<Employee> currentEmployee = employeeService.getEmployeeByEmail(email);
        
        if (currentEmployee.isPresent()) {
            Employee employee = currentEmployee.get();
            List<PerformanceReview> reviews;
            
            if (employee.getRole() == Employee.Role.MANAGER || employee.getRole() == Employee.Role.HR) {
                reviews = performanceReviewService.getAllPerformanceReviews();
            } else {
                reviews = performanceReviewService.getPerformanceReviewsByEmployeeId(employee.getId());
            }
            
            model.addAttribute("reviews", reviews);
            model.addAttribute("currentEmployee", employee);
        }
        
        return "performance-reviews/list";
    }

    @GetMapping("/new")
    public String showNewPerformanceReviewForm(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Optional<Employee> currentEmployee = employeeService.getEmployeeByEmail(email);
        
        if (currentEmployee.isPresent()) {
            Employee reviewer = currentEmployee.get();
            model.addAttribute("review", new PerformanceReview());
            model.addAttribute("reviewer", reviewer);
            
            // Get subordinates if manager, or all employees if HR
            List<Employee> availableEmployees;
            if (reviewer.getRole() == Employee.Role.HR) {
                availableEmployees = employeeService.getAllActiveEmployees();
            } else {
                availableEmployees = employeeService.getSubordinates(reviewer.getId());
            }
            
            model.addAttribute("employees", availableEmployees);
            return "performance-reviews/form";
        }
        
        return "redirect:/performance-reviews";
    }

    @PostMapping
    public String savePerformanceReview(@Valid @ModelAttribute PerformanceReview review,
                                       BindingResult bindingResult,
                                       @RequestParam Long employeeId,
                                       RedirectAttributes redirectAttributes,
                                       Model model) {
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Optional<Employee> currentEmployee = employeeService.getEmployeeByEmail(email);
        
        if (bindingResult.hasErrors() || !currentEmployee.isPresent()) {
            Employee reviewer = currentEmployee.get();
            model.addAttribute("reviewer", reviewer);
            
            List<Employee> availableEmployees;
            if (reviewer.getRole() == Employee.Role.HR) {
                availableEmployees = employeeService.getAllActiveEmployees();
            } else {
                availableEmployees = employeeService.getSubordinates(reviewer.getId());
            }
            
            model.addAttribute("employees", availableEmployees);
            return "performance-reviews/form";
        }

        Optional<Employee> employee = employeeService.getEmployeeById(employeeId);
        if (employee.isPresent()) {
            review.setEmployee(employee.get());
            review.setReviewer(currentEmployee.get());
            performanceReviewService.savePerformanceReview(review);
            redirectAttributes.addFlashAttribute("successMessage", "Performance review saved successfully!");
        }

        return "redirect:/performance-reviews";
    }

    @GetMapping("/{id}")
    public String viewPerformanceReview(@PathVariable Long id, Model model) {
        Optional<PerformanceReview> review = performanceReviewService.getPerformanceReviewById(id);
        if (review.isPresent()) {
            model.addAttribute("review", review.get());
            return "performance-reviews/view";
        }
        return "redirect:/performance-reviews";
    }

    @GetMapping("/{id}/edit")
    public String showEditPerformanceReviewForm(@PathVariable Long id, Model model) {
        Optional<PerformanceReview> review = performanceReviewService.getPerformanceReviewById(id);
        if (review.isPresent()) {
            model.addAttribute("review", review.get());
            model.addAttribute("employees", employeeService.getAllActiveEmployees());
            return "performance-reviews/form";
        }
        return "redirect:/performance-reviews";
    }

    @PostMapping("/{id}/submit")
    public String submitPerformanceReview(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        performanceReviewService.submitPerformanceReview(id);
        redirectAttributes.addFlashAttribute("successMessage", "Performance review submitted successfully!");
        return "redirect:/performance-reviews";
    }
}
