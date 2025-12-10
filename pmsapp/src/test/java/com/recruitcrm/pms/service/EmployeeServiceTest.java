package com.recruitcrm.pms.service;

import com.recruitcrm.pms.dto.EmployeeDetailDto;
import com.recruitcrm.pms.dto.EmployeeListDto;
import com.recruitcrm.pms.model.*;
import com.recruitcrm.pms.repository.EmployeeProjectRepository;
import com.recruitcrm.pms.repository.EmployeeRepository;
import com.recruitcrm.pms.repository.PerformanceReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private PerformanceReviewRepository performanceReviewRepository;

    @Mock
    private EmployeeProjectRepository employeeProjectRepository;

    @InjectMocks
    private EmployeeService employeeService;

    private Employee testEmployee;
    private Department testDepartment;
    private Project testProject;
    private PerformanceReview testReview;

    @BeforeEach
    void setUp() {
        // Setup test department
        testDepartment = new Department();
        testDepartment.setId(1L);
        testDepartment.setName("Engineering");
        testDepartment.setBudget(new BigDecimal("100000.00"));

        // Setup test employee
        testEmployee = new Employee();
        testEmployee.setId(1L);
        testEmployee.setName("John Doe");
        testEmployee.setEmail("john.doe@example.com");
        testEmployee.setDepartment(testDepartment);
        testEmployee.setDateOfJoining(LocalDate.of(2020, 1, 1));
        testEmployee.setSalary(new BigDecimal("75000.00"));
        testEmployee.setManager(null);
        testEmployee.setEmployeeProjects(new ArrayList<>());
        testEmployee.setPerformanceReviews(new ArrayList<>());

        // Setup test project
        testProject = new Project();
        testProject.setId(1L);
        testProject.setName("Project Alpha");
        testProject.setStartDate(LocalDate.of(2023, 1, 1));
        testProject.setEndDate(LocalDate.of(2023, 12, 31));
        testProject.setDepartment(testDepartment);

        // Setup test review
        testReview = new PerformanceReview();
        testReview.setId(1L);
        testReview.setEmployee(testEmployee);
        testReview.setReviewDate(LocalDate.of(2023, 6, 1));
        testReview.setScore(8.5);
        testReview.setReviewComments("Excellent performance");
    }

    @Test
    void testGetEmployeesWithFilters_NoFilters_Success() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 20);
        List<Employee> employees = Arrays.asList(testEmployee);
        Page<Employee> employeePage = new PageImpl<>(employees, pageable, 1);

        when(employeeRepository.findEmployeesWithFilters(null, null, null, null, pageable))
                .thenReturn(employeePage);

        // Act
        Page<EmployeeListDto> result = employeeService.getEmployeesWithFilters(
                null, null, null, null, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("John Doe", result.getContent().get(0).getName());
        verify(employeeRepository, times(1)).findEmployeesWithFilters(null, null, null, null, pageable);
    }

    @Test
    void testGetEmployeesWithFilters_WithPerformanceFilter_Success() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 20);
        LocalDate reviewDate = LocalDate.of(2023, 6, 1);
        Double performanceScore = 8.0;
        List<Employee> employees = Arrays.asList(testEmployee);
        Page<Employee> employeePage = new PageImpl<>(employees, pageable, 1);

        when(employeeRepository.findEmployeesWithFilters(performanceScore, reviewDate, null, null, pageable))
                .thenReturn(employeePage);

        // Act
        Page<EmployeeListDto> result = employeeService.getEmployeesWithFilters(
                performanceScore, reviewDate, null, null, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(employeeRepository, times(1))
                .findEmployeesWithFilters(performanceScore, reviewDate, null, null, pageable);
    }

    @Test
    void testGetEmployeesWithFilters_PerformanceScoreWithoutDate_ThrowsException() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 20);
        Double performanceScore = 8.0;

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            employeeService.getEmployeesWithFilters(performanceScore, null, null, null, pageable);
        });

        assertEquals("Both performanceScore and reviewDate must be provided together or both should be null", 
                exception.getMessage());
        verify(employeeRepository, never()).findEmployeesWithFilters(any(), any(), any(), any(), any());
    }

    @Test
    void testGetEmployeesWithFilters_ReviewDateWithoutScore_ThrowsException() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 20);
        LocalDate reviewDate = LocalDate.of(2023, 6, 1);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            employeeService.getEmployeesWithFilters(null, reviewDate, null, null, pageable);
        });

        assertEquals("Both performanceScore and reviewDate must be provided together or both should be null", 
                exception.getMessage());
        verify(employeeRepository, never()).findEmployeesWithFilters(any(), any(), any(), any(), any());
    }

    @Test
    void testGetEmployeesWithFilters_InvalidPerformanceScore_ThrowsException() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 20);
        LocalDate reviewDate = LocalDate.of(2023, 6, 1);
        Double invalidScore = 15.0; // Score > 10

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            employeeService.getEmployeesWithFilters(invalidScore, reviewDate, null, null, pageable);
        });

        assertEquals("Performance score must be between 0 and 10", exception.getMessage());
        verify(employeeRepository, never()).findEmployeesWithFilters(any(), any(), any(), any(), any());
    }

    @Test
    void testGetEmployeesWithFilters_WithDepartmentFilter_Success() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 20);
        List<String> departments = Arrays.asList("Engineering", "Sales");
        List<Employee> employees = Arrays.asList(testEmployee);
        Page<Employee> employeePage = new PageImpl<>(employees, pageable, 1);

        when(employeeRepository.findEmployeesWithFilters(null, null, departments, null, pageable))
                .thenReturn(employeePage);

        // Act
        Page<EmployeeListDto> result = employeeService.getEmployeesWithFilters(
                null, null, departments, null, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Engineering", result.getContent().get(0).getDepartmentName());
        verify(employeeRepository, times(1))
                .findEmployeesWithFilters(null, null, departments, null, pageable);
    }

    @Test
    void testGetEmployeeDetail_ValidId_Success() {
        // Arrange
        Long employeeId = 1L;
        
        // Setup employee projects
        EmployeeProject employeeProject = new EmployeeProject();
        employeeProject.setEmployeeId(employeeId);
        employeeProject.setProjectId(1L);
        employeeProject.setProject(testProject);
        employeeProject.setRole("Developer");
        employeeProject.setAssignedDate(LocalDate.of(2023, 1, 1));
        testEmployee.setEmployeeProjects(Arrays.asList(employeeProject));

        List<PerformanceReview> reviews = Arrays.asList(testReview);

        when(employeeRepository.findByIdWithDetails(employeeId))
                .thenReturn(Optional.of(testEmployee));
        when(performanceReviewRepository.findTop3ByEmployeeIdOrderByReviewDateDesc(employeeId))
                .thenReturn(reviews);

        // Act
        Optional<EmployeeDetailDto> result = employeeService.getEmployeeDetail(employeeId);

        // Assert
        assertTrue(result.isPresent());
        EmployeeDetailDto dto = result.get();
        assertEquals("John Doe", dto.getName());
        assertEquals("john.doe@example.com", dto.getEmail());
        assertNotNull(dto.getDepartment());
        assertEquals("Engineering", dto.getDepartment().getName());
        assertEquals(1, dto.getProjects().size());
        assertEquals("Project Alpha", dto.getProjects().get(0).getName());
        assertEquals(1, dto.getLastThreeReviews().size());
        assertEquals(8.5, dto.getLastThreeReviews().get(0).getScore());

        verify(employeeRepository, times(1)).findByIdWithDetails(employeeId);
        verify(performanceReviewRepository, times(1))
                .findTop3ByEmployeeIdOrderByReviewDateDesc(employeeId);
    }

    @Test
    void testGetEmployeeDetail_InvalidId_ThrowsException() {
        // Arrange
        Long invalidId = -1L;

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            employeeService.getEmployeeDetail(invalidId);
        });

        assertEquals("Employee ID must be a positive number", exception.getMessage());
        verify(employeeRepository, never()).findByIdWithDetails(any());
    }

    @Test
    void testGetEmployeeDetail_NullId_ThrowsException() {
        // Arrange
        Long nullId = null;

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            employeeService.getEmployeeDetail(nullId);
        });

        assertEquals("Employee ID must be a positive number", exception.getMessage());
        verify(employeeRepository, never()).findByIdWithDetails(any());
    }

    @Test
    void testGetEmployeeDetail_EmployeeNotFound_ReturnsEmpty() {
        // Arrange
        Long employeeId = 999L;
        when(employeeRepository.findByIdWithDetails(employeeId))
                .thenReturn(Optional.empty());

        // Act
        Optional<EmployeeDetailDto> result = employeeService.getEmployeeDetail(employeeId);

        // Assert
        assertFalse(result.isPresent());
        verify(employeeRepository, times(1)).findByIdWithDetails(employeeId);
        verify(performanceReviewRepository, never()).findTop3ByEmployeeIdOrderByReviewDateDesc(any());
    }

    @Test
    void testGetEmployeeDetail_WithManager_Success() {
        // Arrange
        Long employeeId = 1L;
        Employee manager = new Employee();
        manager.setId(2L);
        manager.setName("Jane Manager");
        testEmployee.setManager(manager);

        when(employeeRepository.findByIdWithDetails(employeeId))
                .thenReturn(Optional.of(testEmployee));
        when(performanceReviewRepository.findTop3ByEmployeeIdOrderByReviewDateDesc(employeeId))
                .thenReturn(new ArrayList<>());

        // Act
        Optional<EmployeeDetailDto> result = employeeService.getEmployeeDetail(employeeId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals("Jane Manager", result.get().getManagerName());
    }

    @Test
    void testConvertToListDto_WithAllFields_Success() {
        // Arrange
        Employee manager = new Employee();
        manager.setName("Manager Name");
        testEmployee.setManager(manager);

        // Act
        Page<Employee> employeePage = new PageImpl<>(Arrays.asList(testEmployee));
        when(employeeRepository.findEmployeesWithFilters(null, null, null, null, PageRequest.of(0, 20)))
                .thenReturn(employeePage);
        
        Page<EmployeeListDto> result = employeeService.getEmployeesWithFilters(
                null, null, null, null, PageRequest.of(0, 20));

        // Assert
        EmployeeListDto dto = result.getContent().get(0);
        assertEquals(1L, dto.getId());
        assertEquals("John Doe", dto.getName());
        assertEquals("john.doe@example.com", dto.getEmail());
        assertEquals("Engineering", dto.getDepartmentName());
        assertEquals(LocalDate.of(2020, 1, 1), dto.getDateOfJoining());
        assertEquals(new BigDecimal("75000.00"), dto.getSalary());
        assertEquals("Manager Name", dto.getManagerName());
    }

    @Test
    void testConvertToListDto_NullDepartment_Success() {
        // Arrange
        testEmployee.setDepartment(null);
        Page<Employee> employeePage = new PageImpl<>(Arrays.asList(testEmployee));

        when(employeeRepository.findEmployeesWithFilters(null, null, null, null, PageRequest.of(0, 20)))
                .thenReturn(employeePage);

        // Act
        Page<EmployeeListDto> result = employeeService.getEmployeesWithFilters(
                null, null, null, null, PageRequest.of(0, 20));

        // Assert
        EmployeeListDto dto = result.getContent().get(0);
        assertNull(dto.getDepartmentName());
    }

    @Test
    void testGetEmployeesWithFilters_WithAllFilters_Success() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 20);
        Double performanceScore = 8.0;
        LocalDate reviewDate = LocalDate.of(2023, 6, 1);
        List<String> departments = Arrays.asList("Engineering");
        List<String> projects = Arrays.asList("Project Alpha");
        
        List<Employee> employees = Arrays.asList(testEmployee);
        Page<Employee> employeePage = new PageImpl<>(employees, pageable, 1);

        when(employeeRepository.findEmployeesWithFilters(
                performanceScore, reviewDate, departments, projects, pageable))
                .thenReturn(employeePage);

        // Act
        Page<EmployeeListDto> result = employeeService.getEmployeesWithFilters(
                performanceScore, reviewDate, departments, projects, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(employeeRepository, times(1))
                .findEmployeesWithFilters(performanceScore, reviewDate, departments, projects, pageable);
    }
}
