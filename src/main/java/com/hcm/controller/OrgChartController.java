package com.hcm.controller;

import com.hcm.entity.Employee;
import com.hcm.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/org-chart")
public class OrgChartController {

    @Autowired
    private EmployeeService employeeService;

    @GetMapping
    public String showOrgChart(Model model) {
        List<Employee> topLevelManagers = employeeService.getTopLevelManagers();
        model.addAttribute("topLevelManagers", topLevelManagers);
        return "org-chart/view";
    }

    @GetMapping("/data")
    @ResponseBody
    public List<Map<String, Object>> getOrgChartData() {
        List<Map<String, Object>> orgData = new ArrayList<>();
        List<Employee> allEmployees = employeeService.getAllActiveEmployees();
        
        for (Employee employee : allEmployees) {
            Map<String, Object> nodeData = new HashMap<>();
            nodeData.put("id", employee.getId());
            nodeData.put("name", employee.getFullName());
            nodeData.put("title", employee.getJobTitle());
            nodeData.put("department", employee.getDepartment());
            nodeData.put("managerId", employee.getManager() != null ? employee.getManager().getId() : null);
            orgData.add(nodeData);
        }
        
        return orgData;
    }
}
