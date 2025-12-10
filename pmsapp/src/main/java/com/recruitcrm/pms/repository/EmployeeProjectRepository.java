package com.recruitcrm.pms.repository;

import com.recruitcrm.pms.model.EmployeeProject;
import com.recruitcrm.pms.model.EmployeeProjectId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeProjectRepository extends JpaRepository<EmployeeProject, EmployeeProjectId> {
    List<EmployeeProject> findByEmployeeId(Long employeeId);
}