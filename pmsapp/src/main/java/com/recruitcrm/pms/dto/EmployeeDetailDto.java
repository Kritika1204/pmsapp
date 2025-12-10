package com.recruitcrm.pms.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeDetailDto {
    private Long id;
    private String name;
    private String email;
    private DepartmentDto department;
    private LocalDate dateOfJoining;
    private BigDecimal salary;
    private String managerName;
    private List<ProjectDto> projects;
    private List<PerformanceReviewDto> lastThreeReviews;
    
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DepartmentDto {
        private Long id;
        private String name;
        private BigDecimal budget;
    }
    
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ProjectDto {
        private Long id;
        private String name;
        private LocalDate startDate;
        private LocalDate endDate;
        private String role;
        private LocalDate assignedDate;
    }
    
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PerformanceReviewDto {
        private Long id;
        private LocalDate reviewDate;
        private Double score;
        private String reviewComments;
    }
}