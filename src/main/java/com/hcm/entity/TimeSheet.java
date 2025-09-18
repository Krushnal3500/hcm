package com.hcm.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "timesheets")
public class Timesheet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "week_starting")
    private LocalDate weekStarting;

    @Column(name = "monday_hours")
    private Double mondayHours = 0.0;

    @Column(name = "tuesday_hours")
    private Double tuesdayHours = 0.0;

    @Column(name = "wednesday_hours")
    private Double wednesdayHours = 0.0;

    @Column(name = "thursday_hours")
    private Double thursdayHours = 0.0;

    @Column(name = "friday_hours")
    private Double fridayHours = 0.0;

    @Column(name = "saturday_hours")
    private Double saturdayHours = 0.0;

    @Column(name = "sunday_hours")
    private Double sundayHours = 0.0;

    @Column(name = "total_hours")
    private Double totalHours = 0.0;

    @Enumerated(EnumType.STRING)
    private TimesheetStatus status = TimesheetStatus.DRAFT;

    @Column(name = "submitted_date")
    private LocalDate submittedDate;

    @Column(name = "approved_date")
    private LocalDate approvedDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private Employee approvedBy;

    @Column(name = "comments", columnDefinition = "TEXT")
    private String comments;

    // Constructors
    public Timesheet() {}

    public Timesheet(Employee employee, LocalDate weekStarting) {
        this.employee = employee;
        this.weekStarting = weekStarting;
        calculateTotalHours();
    }

    // Method to calculate total hours
    public void calculateTotalHours() {
        this.totalHours = (mondayHours != null ? mondayHours : 0.0) +
                         (tuesdayHours != null ? tuesdayHours : 0.0) +
                         (wednesdayHours != null ? wednesdayHours : 0.0) +
                         (thursdayHours != null ? thursdayHours : 0.0) +
                         (fridayHours != null ? fridayHours : 0.0) +
                         (saturdayHours != null ? saturdayHours : 0.0) +
                         (sundayHours != null ? sundayHours : 0.0);
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Employee getEmployee() { return employee; }
    public void setEmployee(Employee employee) { this.employee = employee; }

    public LocalDate getWeekStarting() { return weekStarting; }
    public void setWeekStarting(LocalDate weekStarting) { this.weekStarting = weekStarting; }

    public Double getMondayHours() { return mondayHours; }
    public void setMondayHours(Double mondayHours) { 
        this.mondayHours = mondayHours; 
        calculateTotalHours();
    }

    public Double getTuesdayHours() { return tuesdayHours; }
    public void setTuesdayHours(Double tuesdayHours) { 
        this.tuesdayHours = tuesdayHours; 
        calculateTotalHours();
    }

    public Double getWednesdayHours() { return wednesdayHours; }
    public void setWednesdayHours(Double wednesdayHours) { 
        this.wednesdayHours = wednesdayHours; 
        calculateTotalHours();
    }

    public Double getThursdayHours() { return thursdayHours; }
    public void setThursdayHours(Double thursdayHours) { 
        this.thursdayHours = thursdayHours; 
        calculateTotalHours();
    }

    public Double getFridayHours() { return fridayHours; }
    public void setFridayHours(Double fridayHours) { 
        this.fridayHours = fridayHours; 
        calculateTotalHours();
    }

    public Double getSaturdayHours() { return saturdayHours; }
    public void setSaturdayHours(Double saturdayHours) { 
        this.saturdayHours = saturdayHours; 
        calculateTotalHours();
    }

    public Double getSundayHours() { return sundayHours; }
    public void setSundayHours(Double sundayHours) { 
        this.sundayHours = sundayHours; 
        calculateTotalHours();
    }

    public Double getTotalHours() { return totalHours; }
    public void setTotalHours(Double totalHours) { this.totalHours = totalHours; }

    public TimesheetStatus getStatus() { return status; }
    public void setStatus(TimesheetStatus status) { this.status = status; }

    public LocalDate getSubmittedDate() { return submittedDate; }
    public void setSubmittedDate(LocalDate submittedDate) { this.submittedDate = submittedDate; }

    public LocalDate getApprovedDate() { return approvedDate; }
    public void setApprovedDate(LocalDate approvedDate) { this.approvedDate = approvedDate; }

    public Employee getApprovedBy() { return approvedBy; }
    public void setApprovedBy(Employee approvedBy) { this.approvedBy = approvedBy; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }

    public enum TimesheetStatus {
        DRAFT, SUBMITTED, APPROVED, REJECTED
    }
}
