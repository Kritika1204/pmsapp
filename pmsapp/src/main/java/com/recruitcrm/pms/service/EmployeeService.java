package com.recruitcrm.pms.service;

import com.recruitcrm.pms.dto.EmployeeDetailDto;
import com.recruitcrm.pms.dto.EmployeeListDto;
import com.recruitcrm.pms.model.Employee;
import com.recruitcrm.pms.model.EmployeeProject;
import com.recruitcrm.pms.model.PerformanceReview;
import com.recruitcrm.pms.repository.EmployeeProjectRepository;
import com.recruitcrm.pms.repository.EmployeeRepository;
import com.recruitcrm.pms.repository.PerformanceReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeService {
    
    private final EmployeeRepository employeeRepository;
    private final PerformanceReviewRepository performanceReviewRepository;
    private final EmployeeProjectRepository employeeProjectRepository;
    
    public Page<EmployeeListDto> getEmployeesWithFilters(Double performanceScore, LocalDate reviewDate, 
                                                        List<String> departments, List<String> projects, Pageable pageable) {
        // Validate that both performanceScore and reviewDate are provided together
        if ((performanceScore != null && reviewDate == null) || (performanceScore == null && reviewDate != null)) {
            throw new IllegalArgumentException("Both performanceScore and reviewDate must be provided together or both should be null");
        }
        
        // Validate performance score range if provided
        if (performanceScore != null && (performanceScore < 0 || performanceScore > 10)) {
            throw new IllegalArgumentException("Performance score must be between 0 and 10");
        }
        
        // Convert empty lists to null to avoid query issues
        List<String> depts = (departments != null && departments.isEmpty()) ? null : departments;
        List<String> projs = (projects != null && projects.isEmpty()) ? null : projects;
        
        Page<Employee> employees = employeeRepository.findEmployeesWithFilters(
                performanceScore, reviewDate, depts, projs, pageable);
        
        return employees.map(this::convertToListDto);
    }
    
    public Optional<EmployeeDetailDto> getEmployeeDetail(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Employee ID must be a positive number");
        }
        
        return employeeRepository.findByIdWithDetails(id)
                .map(this::convertToDetailDto);
    }
    
    private EmployeeListDto convertToListDto(Employee employee) {
        return new EmployeeListDto(
                employee.getId(),
                employee.getName(),
                employee.getEmail(),
                employee.getDepartment() != null ? employee.getDepartment().getName() : null,
                employee.getDateOfJoining(),
                employee.getSalary(),
                employee.getManager() != null ? employee.getManager().getName() : null
        );
    }
    
    private EmployeeDetailDto convertToDetailDto(Employee employee) {
        EmployeeDetailDto dto = new EmployeeDetailDto();
        dto.setId(employee.getId());
        dto.setName(employee.getName());
        dto.setEmail(employee.getEmail());
        dto.setDateOfJoining(employee.getDateOfJoining());
        dto.setSalary(employee.getSalary());
        dto.setManagerName(employee.getManager() != null ? employee.getManager().getName() : null);
        
        // Department
        if (employee.getDepartment() != null) {
            dto.setDepartment(new EmployeeDetailDto.DepartmentDto(
                    employee.getDepartment().getId(),
                    employee.getDepartment().getName(),
                    employee.getDepartment().getBudget()
            ));
        }
        
        // Projects - Use eagerly fetched data from JOIN FETCH
        if (employee.getEmployeeProjects() != null) {
            dto.setProjects(employee.getEmployeeProjects().stream()
                    .map(ep -> new EmployeeDetailDto.ProjectDto(
                            ep.getProject().getId(),
                            ep.getProject().getName(),
                            ep.getProject().getStartDate(),
                            ep.getProject().getEndDate(),
                            ep.getRole(),
                            ep.getAssignedDate()
                    ))
                    .collect(Collectors.toList()));
        }
        
        // Last 3 performance reviews - Still need separate query for ordering and limiting
        List<PerformanceReview> reviews = performanceReviewRepository
                .findTop3ByEmployeeIdOrderByReviewDateDesc(employee.getId());
        dto.setLastThreeReviews(reviews.stream()
                .map(pr -> new EmployeeDetailDto.PerformanceReviewDto(
                        pr.getId(),
                        pr.getReviewDate(),
                        pr.getScore(),
                        pr.getReviewComments()
                ))
                .collect(Collectors.toList()));
        
        return dto;
    }
}