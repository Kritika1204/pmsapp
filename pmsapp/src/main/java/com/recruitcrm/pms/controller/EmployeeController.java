package com.recruitcrm.pms.controller;

import com.recruitcrm.pms.dto.EmployeeDetailDto;
import com.recruitcrm.pms.dto.EmployeeListDto;
import com.recruitcrm.pms.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Employee", description = "Employee management APIs")
public class EmployeeController {
    
    private final EmployeeService employeeService;
    
    @GetMapping
    @Operation(summary = "Get employees with filters", description = "Retrieve employees with optional filters for performance, department, and projects")
    public ResponseEntity<Page<EmployeeListDto>> getEmployees(
            @Parameter(description = "Minimum performance score") @RequestParam(required = false) Double performanceScore,
            @Parameter(description = "Review date for performance filter") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate reviewDate,
            @Parameter(description = "Department names to filter by") @RequestParam(required = false) List<String> departments,
            @Parameter(description = "Project names to filter by") @RequestParam(required = false) List<String> projects,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") @Min(0) int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        
        log.info("Fetching employees with filters - score: {}, reviewDate: {}, departments: {}, projects: {}, page: {}, size: {}", 
                performanceScore, reviewDate, departments, projects, page, size);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<EmployeeListDto> employees = employeeService.getEmployeesWithFilters(
                performanceScore, reviewDate, departments, projects, pageable);
        
        log.info("Found {} employees", employees.getTotalElements());
        return ResponseEntity.ok(employees);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get employee details", description = "Retrieve detailed employee information including department, projects, and last 3 performance reviews")
    public ResponseEntity<EmployeeDetailDto> getEmployeeDetail(
            @Parameter(description = "Employee ID") @PathVariable @Min(1) Long id) {
        
        log.info("Fetching employee details for ID: {}", id);
        
        return employeeService.getEmployeeDetail(id)
                .map(employee -> {
                    log.info("Employee found: {}", employee.getName());
                    return ResponseEntity.ok(employee);
                })
                .orElseGet(() -> {
                    log.warn("Employee not found with ID: {}", id);
                    return ResponseEntity.notFound().build();
                });
    }
}