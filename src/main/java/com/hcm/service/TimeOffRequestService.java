package com.hcm.service;

import com.hcm.entity.Employee;
import com.hcm.entity.TimeOffRequest;
import com.hcm.repository.TimeOffRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TimeOffRequestService {

    @Autowired
    private TimeOffRequestRepository timeOffRequestRepository;

    public List<TimeOffRequest> getAllTimeOffRequests() {
        return timeOffRequestRepository.findAll();
    }

    public Optional<TimeOffRequest> getTimeOffRequestById(Long id) {
        return timeOffRequestRepository.findById(id);
    }

    public List<TimeOffRequest> getTimeOffRequestsByEmployeeId(Long employeeId) {
        return timeOffRequestRepository.findByEmployeeIdOrderByRequestedDateDesc(employeeId);
    }

    public TimeOffRequest saveTimeOffRequest(TimeOffRequest timeOffRequest) {
        if (timeOffRequest.getRequestedDate() == null) {
            timeOffRequest.setRequestedDate(LocalDate.now());
        }
        timeOffRequest.calculateTotalDays();
        return timeOffRequestRepository.save(timeOffRequest);
    }

    public TimeOffRequest approveTimeOffRequest(Long requestId, Employee approver, String comments) {
        Optional<TimeOffRequest> optionalRequest = timeOffRequestRepository.findById(requestId);
        if (optionalRequest.isPresent()) {
            TimeOffRequest request = optionalRequest.get();
            request.setStatus(TimeOffRequest.RequestStatus.APPROVED);
            request.setReviewedDate(LocalDate.now());
            request.setReviewedBy(approver);
            request.setReviewComments(comments);
            return timeOffRequestRepository.save(request);
        }
        return null;
    }

    public TimeOffRequest rejectTimeOffRequest(Long requestId, Employee approver, String comments) {
        Optional<TimeOffRequest> optionalRequest = timeOffRequestRepository.findById(requestId);
        if (optionalRequest.isPresent()) {
            TimeOffRequest request = optionalRequest.get();
            request.setStatus(TimeOffRequest.RequestStatus.REJECTED);
            request.setReviewedDate(LocalDate.now());
            request.setReviewedBy(approver);
            request.setReviewComments(comments);
            return timeOffRequestRepository.save(request);
        }
        return null;
    }

    public List<TimeOffRequest> getPendingRequestsForManager(Long managerId) {
        return timeOffRequestRepository.findPendingRequestsForManager(managerId);
    }

    public void deleteTimeOffRequest(Long id) {
        timeOffRequestRepository.deleteById(id);
    }
}
