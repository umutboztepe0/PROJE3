package com.hrms.dto;

import com.hrms.entity.Department;

public record DepartmentResponse(Long id, String name, String description) {

    public static DepartmentResponse of(Department d) {
        return new DepartmentResponse(d.getId(), d.getName(), d.getDescription());
    }
}
