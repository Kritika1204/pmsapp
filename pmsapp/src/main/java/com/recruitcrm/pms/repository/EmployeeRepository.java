package com.recruitcrm.pms.repository;

import com.recruitcrm.pms.model.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    
    @Query("SELECT DISTINCT e FROM Employee e " +
           "LEFT JOIN e.performanceReviews pr " +
           "LEFT JOIN e.employeeProjects ep " +
           "WHERE ((:performanceScore IS NULL OR :reviewDate IS NULL) OR " +
           "       (pr.reviewDate = :reviewDate AND pr.score >= :performanceScore)) " +
           "AND (COALESCE(:departments, NULL) IS NULL OR e.department.name IN :departments) " +
           "AND (COALESCE(:projects, NULL) IS NULL OR ep.project.name IN :projects)")
    Page<Employee> findEmployeesWithFilters(
            @Param("performanceScore") Double performanceScore,
            @Param("reviewDate") LocalDate reviewDate,
            @Param("departments") List<String> departments,
            @Param("projects") List<String> projects,
            Pageable pageable
    );
    
    @Query("SELECT DISTINCT e FROM Employee e " +
           "LEFT JOIN FETCH e.department " +
           "LEFT JOIN FETCH e.manager " +
           "LEFT JOIN FETCH e.employeeProjects ep " +
           "LEFT JOIN FETCH ep.project " +
           "WHERE e.id = :id")
    Optional<Employee> findByIdWithDetails(@Param("id") Long id);
}