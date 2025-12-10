package com.recruitcrm.pms.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "employee_projects", indexes = {
    @Index(name = "idx_emp_proj_employee_id", columnList = "employee_id"),
    @Index(name = "idx_emp_proj_project_id", columnList = "project_id"),
    @Index(name = "idx_emp_proj_assigned_date", columnList = "assigned_date")
})
@IdClass(EmployeeProjectId.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeProject {
    
    @Id
    @Column(name = "employee_id")
    private Long employeeId;
    
    @Id
    @Column(name = "project_id")
    private Long projectId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", insertable = false, updatable = false)
    private Employee employee;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", insertable = false, updatable = false)
    private Project project;
    
    @Column(name = "assigned_date", nullable = false)
    private LocalDate assignedDate;
    
    @Column(nullable = false)
    private String role;
}