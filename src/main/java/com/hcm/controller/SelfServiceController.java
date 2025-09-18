package com.hcm.controller;

import com.hcm.entity.Employee;
import com.hcm.entity.TimeOffRequest;
import com.hcm.service.EmployeeService;
import com.hcm.service.TimeOffRequestService;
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
@RequestMapping("/self-service")
public class SelfServiceController {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private TimeOffRequestService timeOffRequestService;

    @GetMapping
    public String selfServicePortal(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Optional<Employee> employee = employeeService.getEmployeeByEmail(email);
        
        if (employee.isPresent()) {
            Employee emp = employee.get();
            model.addAttribute("employee", emp);
            
            // Get recent time off requests
            List<TimeOffRequest> recentRequests = timeOffRequestService.getTimeOffRequestsByEmployeeId(emp.getId());
            model.addAttribute("recentRequests", recentRequests.stream().limit(5).toList());
        }
        
        return "self-service/portal";
    }

    @GetMapping("/profile")
    public String viewProfile(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Optional<Employee> employee = employeeService.getEmployeeByEmail(email);
        
        if (employee.isPresent()) {
            model.addAttribute("employee", employee.get());
        }
        
        return "self-service/profile";
    }

    @GetMapping("/time-off-requests")
    public String listTimeOffRequests(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Optional<Employee> employee = employeeService.getEmployeeByEmail(email);
        
        if (employee.isPresent()) {
            List<TimeOffRequest> requests = timeOffRequestService.getTimeOffRequestsByEmployeeId(employee.get().getId());
            model.addAttribute("requests", requests);
            model.addAttribute("employee", employee.get());
        }
        
        return "self-service/time-off-requests";
    }

    @GetMapping("/time-off-requests/new")
    public String showNewTimeOffRequestForm(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Optional<Employee> employee = employeeService.getEmployeeByEmail(email);
        
        if (employee.isPresent()) {
            model.addAttribute("request", new TimeOffRequest());
            model.addAttribute("employee", employee.get());
            model.addAttribute("timeOffTypes", TimeOffRequest.TimeOffType.values());
        }
        
        return "self-service/time-off-request-form";
    }

    @PostMapping("/time-off-requests")
    public String saveTimeOffRequest(@Valid @ModelAttribute TimeOffRequest request,
                                    BindingResult bindingResult,
                                    RedirectAttributes redirectAttributes,
                                    Model model) {
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Optional<Employee> employee = employeeService.getEmployeeByEmail(email);
        
        if (bindingResult.hasErrors() || !employee.isPresent()) {
            if (employee.isPresent()) {
                model.addAttribute("employee", employee.get());
                model.addAttribute("timeOffTypes", TimeOffRequest.TimeOffType.values());
            }
            return "self-service/time-off-request-form";
        }

        request.setEmployee(employee.get());
        timeOffRequestService.saveTimeOffRequest(request);
        redirectAttributes.addFlashAttribute("successMessage", "Time off request submitted successfully!");
        
        return "redirect:/self-service/time-off-requests";
    }

    @GetMapping("/time-off-requests/{id}")
    public String viewTimeOffRequest(@PathVariable Long id, Model model) {
        Optional<TimeOffRequest> request = timeOffRequestService.getTimeOffRequestById(id);
        if (request.isPresent()) {
            model.addAttribute("request", request.get());
            return "self-service/time-off-request-view";
        }
        return "redirect:/self-service/time-off-requests";
    }
}
