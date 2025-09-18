package com.hcm.repository;

import com.hcm.entity.Timesheet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TimesheetRepository extends JpaRepository<Timesheet, Long> {
    
    List<Timesheet> findByEmployeeId(Long employeeId);
    
    Optional<Timesheet> findByEmployeeIdAndWeekStarting(Long employeeId, LocalDate weekStarting);
    
    List<Timesheet> findByEmployeeIdOrderByWeekStartingDesc(Long employeeId);
    
    List<Timesheet> findByStatus(Timesheet.TimesheetStatus status);
    
    @Query("SELECT t FROM Timesheet t JOIN t.employee e WHERE e.manager.id = :managerId AND t.status = 'SUBMITTED'")
    List<Timesheet> findPendingTimesheetsForManager(@Param("managerId") Long managerId);
}
