package com.recruitcrm.pms.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "performance_reviews", indexes = {
    @Index(name = "idx_perf_review_employee_id", columnList = "employee_id"),
    @Index(name = "idx_perf_review_date", columnList = "review_date"),
    @Index(name = "idx_perf_review_score", columnList = "score"),
    @Index(name = "idx_perf_review_emp_date", columnList = "employee_id,review_date")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PerformanceReview {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;
    
    @Column(name = "review_date", nullable = false)
    private LocalDate reviewDate;
    
    @Column(nullable = false)
    private Double score;
    
    @Column(name = "review_comments", columnDefinition = "TEXT")
    private String reviewComments;
}