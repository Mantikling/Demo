package com.example.demo.dto;

import com.example.demo.entity.Department;
import jakarta.validation.constraints.NotBlank;

public record DepartmentDto(Long deptId, @NotBlank String deptName) {

	public static DepartmentDto from(Department d) {
		return new DepartmentDto(d.getId(), d.getName());
	}
}
