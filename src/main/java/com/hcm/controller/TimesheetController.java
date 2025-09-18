package com.hcm.controller;

import com.hcm.entity.Employee;
import com.hcm.entity.Timesheet;
import com.hcm.service.EmployeeService;
import com.hcm.service.TimesheetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/timesheets")
public class TimesheetController {

    @Autowired
    private TimesheetService timesheetService;

    @Autowired
    private EmployeeService employeeService;

    @GetMapping
    public String listTimesheets(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Optional<Employee> currentEmployee = employeeService.getEmployeeByEmail(email);
        
        if (currentEmployee.isPresent()) {
            Employee employee = currentEmployee.get();
            List<Timesheet> timesheets = timesheetService.getTimesheetsByEmployeeId(employee.getId());
            model.addAttribute("timesheets", timesheets);
            model.addAttribute("currentEmployee", employee);
        }
        
        return "timesheets/list";
    }

    @GetMapping("/new")
    public String showNewTimesheetForm(@RequestParam(required = false) String weekStarting, Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Optional<Employee> currentEmployee = employeeService.getEmployeeByEmail(email);
        
        if (currentEmployee.isPresent()) {
            Employee employee = currentEmployee.get();
            LocalDate weekStart;
            
            if (weekStarting != null && !weekStarting.isEmpty()) {
                weekStart = LocalDate.parse(weekStarting);
            } else {
                weekStart = timesheetService.getStartOfWeek(LocalDate.now());
            }
            
            Optional<Timesheet> existingTimesheet = 
                timesheetService.getTimesheetByEmployeeAndWeek(employee.getId(), weekStart);
            
            Timesheet timesheet;
            if (existingTimesheet.isPresent()) {
                timesheet = existingTimesheet.get();
            } else {
                timesheet = new Timesheet(employee, weekStart);
            }
            
            model.addAttribute("timesheet", timesheet);
            model.addAttribute("employee", employee);
            return "timesheets/form";
        }
        
        return "redirect:/timesheets";
    }

    @PostMapping
    public String saveTimesheet(@Valid @ModelAttribute Timesheet timesheet,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        
        if (bindingResult.hasErrors()) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();
            Optional<Employee> currentEmployee = employeeService.getEmployeeByEmail(email);
            if (currentEmployee.isPresent()) {
                model.addAttribute("employee", currentEmployee.get());
            }
            return "timesheets/form";
        }

        timesheetService.saveTimesheet(timesheet);
        redirectAttributes.addFlashAttribute("successMessage", "Timesheet saved successfully!");
        return "redirect:/timesheets";
    }

    @GetMapping("/{id}")
    public String viewTimesheet(@PathVariable Long id, Model model) {
        Optional<Timesheet> timesheet = timesheetService.getTimesheetById(id);
        if (timesheet.isPresent()) {
            model.addAttribute("timesheet", timesheet.get());
            return "timesheets/view";
        }
        return "redirect:/timesheets";
    }

    @GetMapping("/{id}/edit")
    public String showEditTimesheetForm(@PathVariable Long id, Model model) {
        Optional<Timesheet> timesheet = timesheetService.getTimesheetById(id);
        if (timesheet.isPresent()) {
            Timesheet ts = timesheet.get();
            if (ts.getStatus() == Timesheet.TimesheetStatus.DRAFT) {
                model.addAttribute("timesheet", ts);
                model.addAttribute("employee", ts.getEmployee());
                return "timesheets/form";
            }
        }
        return "redirect:/timesheets";
    }

    @PostMapping("/{id}/submit")
    public String submitTimesheet(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        timesheetService.submitTimesheet(id);
        redirectAttributes.addFlashAttribute("successMessage", "Timesheet submitted for approval!");
        return "redirect:/timesheets";
    }

    @GetMapping("/approvals")
    public String listTimesheetApprovals(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Optional<Employee> currentEmployee = employeeService.getEmployeeByEmail(email);
        
        if (currentEmployee.isPresent()) {
            Employee manager = currentEmployee.get();
            List<Timesheet> pendingTimesheets = timesheetService.getPendingTimesheetsForManager(manager.getId());
            model.addAttribute("pendingTimesheets", pendingTimesheets);
            model.addAttribute("manager", manager);
        }
        
        return "timesheets/approvals";
    }

    @PostMapping("/{id}/approve")
    public String approveTimesheet(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Optional<Employee> currentEmployee = employeeService.getEmployeeByEmail(email);
        
        if (currentEmployee.isPresent()) {
            timesheetService.approveTimesheet(id, currentEmployee.get());
            redirectAttributes.addFlashAttribute("successMessage", "Timesheet approved successfully!");
        }
        
        return "redirect:/timesheets/approvals";
    }

    @PostMapping("/{id}/reject")
    public String rejectTimesheet(@PathVariable Long id,
                                 @RequestParam String comments,
                                 RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Optional<Employee> currentEmployee = employeeService.getEmployeeByEmail(email);
        
        if (currentEmployee.isPresent()) {
            timesheetService.rejectTimesheet(id, currentEmployee.get(), comments);
            redirectAttributes.addFlashAttribute("successMessage", "Timesheet rejected!");
        }
        
        return "redirect:/timesheets/approvals";
    }
}
