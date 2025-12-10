package com.recruitcrm.pms.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeProjectId implements Serializable {
    private Long employeeId;
    private Long projectId;
}