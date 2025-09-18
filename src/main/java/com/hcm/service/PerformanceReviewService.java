package com.hcm.service;

import com.hcm.entity.Employee;
import com.hcm.entity.PerformanceReview;
import com.hcm.repository.PerformanceReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PerformanceReviewService {

    @Autowired
    private PerformanceReviewRepository performanceReviewRepository;

    public List<PerformanceReview> getAllPerformanceReviews() {
        return performanceReviewRepository.findAll();
    }

    public Optional<PerformanceReview> getPerformanceReviewById(Long id) {
        return performanceReviewRepository.findById(id);
    }

    public List<PerformanceReview> getPerformanceReviewsByEmployeeId(Long employeeId) {
        return performanceReviewRepository.findByEmployeeIdOrderByCreatedDateDesc(employeeId);
    }

    public List<PerformanceReview> getPerformanceReviewsByReviewerId(Long reviewerId) {
        return performanceReviewRepository.findByReviewerId(reviewerId);
    }

    public PerformanceReview savePerformanceReview(PerformanceReview performanceReview) {
        if (performanceReview.getCreatedDate() == null) {
            performanceReview.setCreatedDate(LocalDate.now());
        }
        return performanceReviewRepository.save(performanceReview);
    }

    public PerformanceReview createPerformanceReview(Employee employee, Employee reviewer) {
        PerformanceReview review = new PerformanceReview(employee, reviewer);
        return performanceReviewRepository.save(review);
    }

    public PerformanceReview submitPerformanceReview(Long reviewId) {
        Optional<PerformanceReview> optionalReview = performanceReviewRepository.findById(reviewId);
        if (optionalReview.isPresent()) {
            PerformanceReview review = optionalReview.get();
            review.setStatus(PerformanceReview.ReviewStatus.SUBMITTED);
            return performanceReviewRepository.save(review);
        }
        return null;
    }

    public PerformanceReview completePerformanceReview(Long reviewId) {
        Optional<PerformanceReview> optionalReview = performanceReviewRepository.findById(reviewId);
        if (optionalReview.isPresent()) {
            PerformanceReview review = optionalReview.get();
            review.setStatus(PerformanceReview.ReviewStatus.COMPLETED);
            return performanceReviewRepository.save(review);
        }
        return null;
    }

    public void deletePerformanceReview(Long id) {
        performanceReviewRepository.deleteById(id);
    }
}
