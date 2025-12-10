package com.recruitcrm.pms.controller;

import com.recruitcrm.pms.model.*;
import com.recruitcrm.pms.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EmployeeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private PerformanceReviewRepository performanceReviewRepository;

    @Autowired
    private EmployeeProjectRepository employeeProjectRepository;

    private Employee testEmployee;
    private Department testDepartment;
    private Project testProject;

    @BeforeEach
    void setUp() {
        // Clean up database
        employeeProjectRepository.deleteAll();
        performanceReviewRepository.deleteAll();
        employeeRepository.deleteAll();
        projectRepository.deleteAll();
        departmentRepository.deleteAll();

        // Create test department
        testDepartment = new Department();
        testDepartment.setName("Engineering");
        testDepartment.setBudget(new BigDecimal("100000.00"));
        testDepartment = departmentRepository.save(testDepartment);

        // Create test employee
        testEmployee = new Employee();
        testEmployee.setName("John Doe");
        testEmployee.setEmail("john.doe@test.com");
        testEmployee.setDepartment(testDepartment);
        testEmployee.setDateOfJoining(LocalDate.of(2020, 1, 1));
        testEmployee.setSalary(new BigDecimal("75000.00"));
        testEmployee = employeeRepository.save(testEmployee);

        // Create test project
        testProject = new Project();
        testProject.setName("Project Alpha");
        testProject.setStartDate(LocalDate.of(2023, 1, 1));
        testProject.setEndDate(LocalDate.of(2023, 12, 31));
        testProject.setDepartment(testDepartment);
        testProject = projectRepository.save(testProject);

        // Create employee-project relationship
        EmployeeProject employeeProject = new EmployeeProject();
        employeeProject.setEmployeeId(testEmployee.getId());
        employeeProject.setProjectId(testProject.getId());
        employeeProject.setEmployee(testEmployee);
        employeeProject.setProject(testProject);
        employeeProject.setRole("Senior Developer");
        employeeProject.setAssignedDate(LocalDate.of(2023, 1, 1));
        employeeProjectRepository.save(employeeProject);

        // Create performance reviews
        PerformanceReview review1 = new PerformanceReview();
        review1.setEmployee(testEmployee);
        review1.setReviewDate(LocalDate.of(2023, 6, 1));
        review1.setScore(8.5);
        review1.setReviewComments("Excellent performance");
        performanceReviewRepository.save(review1);

        PerformanceReview review2 = new PerformanceReview();
        review2.setEmployee(testEmployee);
        review2.setReviewDate(LocalDate.of(2023, 3, 1));
        review2.setScore(8.0);
        review2.setReviewComments("Good work");
        performanceReviewRepository.save(review2);
    }

    @Test
    void testGetEmployees_NoFilters_Success() throws Exception {
        mockMvc.perform(get("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.content[0].name", is("John Doe")))
                .andExpect(jsonPath("$.content[0].email", is("john.doe@test.com")))
                .andExpect(jsonPath("$.content[0].department", is("Engineering")))
                .andExpect(jsonPath("$.totalElements", greaterThanOrEqualTo(1)));
    }

    @Test
    void testGetEmployees_WithDepartmentFilter_Success() throws Exception {
        mockMvc.perform(get("/api/v1/employees")
                        .param("departments", "Engineering")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.content[0].department", is("Engineering")));
    }

    @Test
    void testGetEmployees_WithProjectFilter_Success() throws Exception {
        mockMvc.perform(get("/api/v1/employees")
                        .param("projects", "Project Alpha")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.content[0].name", is("John Doe")));
    }

    @Test
    void testGetEmployees_WithPerformanceFilter_Success() throws Exception {
        mockMvc.perform(get("/api/v1/employees")
                        .param("performanceScore", "8.0")
                        .param("reviewDate", "2023-06-01")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void testGetEmployees_PerformanceScoreWithoutDate_BadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/employees")
                        .param("performanceScore", "8.0")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Invalid request")))
                .andExpect(jsonPath("$.message", 
                        containsString("Both performanceScore and reviewDate must be provided together")));
    }

    @Test
    void testGetEmployees_InvalidPerformanceScore_BadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/employees")
                        .param("performanceScore", "15.0")
                        .param("reviewDate", "2023-06-01")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Invalid request")))
                .andExpect(jsonPath("$.message", containsString("Performance score must be between 0 and 10")));
    }

    @Test
    void testGetEmployees_WithPagination_Success() throws Exception {
        // Create more employees for pagination test
        for (int i = 0; i < 5; i++) {
            Employee emp = new Employee();
            emp.setName("Employee " + i);
            emp.setEmail("employee" + i + "@test.com");
            emp.setDepartment(testDepartment);
            emp.setDateOfJoining(LocalDate.now());
            emp.setSalary(new BigDecimal("60000.00"));
            employeeRepository.save(emp);
        }

        mockMvc.perform(get("/api/v1/employees")
                        .param("page", "0")
                        .param("size", "3")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(3)))
                .andExpect(jsonPath("$.totalElements", greaterThanOrEqualTo(6)))
                .andExpect(jsonPath("$.size", is(3)))
                .andExpect(jsonPath("$.number", is(0)));
    }

    @Test
    void testGetEmployees_InvalidPageSize_BadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/employees")
                        .param("page", "0")
                        .param("size", "150") // Max is 100
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetEmployees_NegativePage_BadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/employees")
                        .param("page", "-1")
                        .param("size", "20")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetEmployeeDetail_ValidId_Success() throws Exception {
        mockMvc.perform(get("/api/v1/employees/" + testEmployee.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(testEmployee.getId().intValue())))
                .andExpect(jsonPath("$.name", is("John Doe")))
                .andExpect(jsonPath("$.email", is("john.doe@test.com")))
                .andExpect(jsonPath("$.department.name", is("Engineering")))
                .andExpect(jsonPath("$.department.budget", is(100000.00)))
                .andExpect(jsonPath("$.projects", hasSize(1)))
                .andExpect(jsonPath("$.projects[0].name", is("Project Alpha")))
                .andExpect(jsonPath("$.projects[0].role", is("Senior Developer")))
                .andExpect(jsonPath("$.lastThreeReviews", hasSize(2)))
                .andExpect(jsonPath("$.lastThreeReviews[0].score", is(8.5)))
                .andExpect(jsonPath("$.lastThreeReviews[1].score", is(8.0)));
    }

    @Test
    void testGetEmployeeDetail_InvalidId_NotFound() throws Exception {
        mockMvc.perform(get("/api/v1/employees/99999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetEmployeeDetail_NegativeId_BadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/employees/-1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Invalid request")));
    }

    @Test
    void testGetEmployeeDetail_InvalidIdFormat_BadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/employees/invalid")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Invalid parameter type")));
    }

    @Test
    void testGetEmployees_MultipleDepartmentFilters_Success() throws Exception {
        // Create another department and employee
        Department salesDept = new Department();
        salesDept.setName("Sales");
        salesDept.setBudget(new BigDecimal("80000.00"));
        salesDept = departmentRepository.save(salesDept);

        Employee salesEmployee = new Employee();
        salesEmployee.setName("Jane Smith");
        salesEmployee.setEmail("jane.smith@test.com");
        salesEmployee.setDepartment(salesDept);
        salesEmployee.setDateOfJoining(LocalDate.of(2021, 1, 1));
        salesEmployee.setSalary(new BigDecimal("65000.00"));
        employeeRepository.save(salesEmployee);

        mockMvc.perform(get("/api/v1/employees")
                        .param("departments", "Engineering", "Sales")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(2))));
    }

    @Test
    void testGetEmployeeDetail_WithManager_Success() throws Exception {
        // Create manager
        Employee manager = new Employee();
        manager.setName("Manager Name");
        manager.setEmail("manager@test.com");
        manager.setDepartment(testDepartment);
        manager.setDateOfJoining(LocalDate.of(2019, 1, 1));
        manager.setSalary(new BigDecimal("90000.00"));
        manager = employeeRepository.save(manager);

        // Update test employee with manager
        testEmployee.setManager(manager);
        testEmployee = employeeRepository.save(testEmployee);

        mockMvc.perform(get("/api/v1/employees/" + testEmployee.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.managerName", is("Manager Name")));
    }

    @Test
    void testGetEmployeeDetail_LastThreeReviewsOnly() throws Exception {
        // Add more reviews (total 5)
        for (int i = 0; i < 3; i++) {
            PerformanceReview review = new PerformanceReview();
            review.setEmployee(testEmployee);
            review.setReviewDate(LocalDate.of(2022, 3 + i, 1));
            review.setScore(7.0 + i * 0.5);
            review.setReviewComments("Review " + i);
            performanceReviewRepository.save(review);
        }

        mockMvc.perform(get("/api/v1/employees/" + testEmployee.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastThreeReviews", hasSize(3)))
                .andExpect(jsonPath("$.lastThreeReviews[0].reviewDate", is("2023-06-01")))
                .andExpect(jsonPath("$.lastThreeReviews[1].reviewDate", is("2023-03-01")))
                .andExpect(jsonPath("$.lastThreeReviews[2].reviewDate", is("2022-05-01")));
    }

    @Test
    void testGetEmployees_WithAllFilters_Success() throws Exception {
        mockMvc.perform(get("/api/v1/employees")
                        .param("performanceScore", "8.0")
                        .param("reviewDate", "2023-06-01")
                        .param("departments", "Engineering")
                        .param("projects", "Project Alpha")
                        .param("page", "0")
                        .param("size", "20")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void testGetEmployees_EmptyResult_Success() throws Exception {
        mockMvc.perform(get("/api/v1/employees")
                        .param("departments", "NonExistentDepartment")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements", is(0)));
    }

    @Test
    void testGetEmployees_InvalidDateFormat_BadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/employees")
                        .param("performanceScore", "8.0")
                        .param("reviewDate", "invalid-date")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }
}
