package com.hcm.service;

import com.hcm.entity.Employee;
import com.hcm.entity.Timesheet;
import com.hcm.repository.TimesheetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TimesheetService {

    @Autowired
    private TimesheetRepository timesheetRepository;

    public List<Timesheet> getAllTimesheets() {
        return timesheetRepository.findAll();
    }

    public Optional<Timesheet> getTimesheetById(Long id) {
        return timesheetRepository.findById(id);
    }

    public List<Timesheet> getTimesheetsByEmployeeId(Long employeeId) {
        return timesheetRepository.findByEmployeeIdOrderByWeekStartingDesc(employeeId);
    }

    public Optional<Timesheet> getTimesheetByEmployeeAndWeek(Long employeeId, LocalDate weekStarting) {
        return timesheetRepository.findByEmployeeIdAndWeekStarting(employeeId, weekStarting);
    }

    public Timesheet saveTimesheet(Timesheet timesheet) {
        timesheet.calculateTotalHours();
        return timesheetRepository.save(timesheet);
    }

    public Timesheet createTimesheet(Employee employee, LocalDate weekStarting) {
        // Check if timesheet already exists for this week
        Optional<Timesheet> existingTimesheet = 
            timesheetRepository.findByEmployeeIdAndWeekStarting(employee.getId(), weekStarting);
        
        if (existingTimesheet.isPresent()) {
            return existingTimesheet.get();
        }

        Timesheet timesheet = new Timesheet(employee, weekStarting);
        return timesheetRepository.save(timesheet);
    }

    public Timesheet submitTimesheet(Long timesheetId) {
        Optional<Timesheet> optionalTimesheet = timesheetRepository.findById(timesheetId);
        if (optionalTimesheet.isPresent()) {
            Timesheet timesheet = optionalTimesheet.get();
            timesheet.setStatus(Timesheet.TimesheetStatus.SUBMITTED);
            timesheet.setSubmittedDate(LocalDate.now());
            return timesheetRepository.save(timesheet);
        }
        return null;
    }

    public Timesheet approveTimesheet(Long timesheetId, Employee approver) {
        Optional<Timesheet> optionalTimesheet = timesheetRepository.findById(timesheetId);
        if (optionalTimesheet.isPresent()) {
            Timesheet timesheet = optionalTimesheet.get();
            timesheet.setStatus(Timesheet.TimesheetStatus.APPROVED);
            timesheet.setApprovedDate(LocalDate.now());
            timesheet.setApprovedBy(approver);
            return timesheetRepository.save(timesheet);
        }
        return null;
    }

    public Timesheet rejectTimesheet(Long timesheetId, Employee approver, String comments) {
        Optional<Timesheet> optionalTimesheet = timesheetRepository.findById(timesheetId);
        if (optionalTimesheet.isPresent()) {
            Timesheet timesheet = optionalTimesheet.get();
            timesheet.setStatus(Timesheet.TimesheetStatus.REJECTED);
            timesheet.setApprovedBy(approver);
            timesheet.setComments(comments);
            return timesheetRepository.save(timesheet);
        }
        return null;
    }

    public List<Timesheet> getPendingTimesheetsForManager(Long managerId) {
        return timesheetRepository.findPendingTimesheetsForManager(managerId);
    }

    public void deleteTimesheet(Long id) {
        timesheetRepository.deleteById(id);
    }

    public LocalDate getStartOfWeek(LocalDate date) {
        return date.minusDays(date.getDayOfWeek().getValue() - 1);
    }
}
