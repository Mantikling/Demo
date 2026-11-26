package com.example.demo.dto;

import com.example.demo.entity.Employee;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeDto(
		Long empId,
		@NotBlank String name,
		@NotNull Long deptId,
		@NotNull @PositiveOrZero BigDecimal salary,
		@NotNull LocalDate hireDate) {

	public static EmployeeDto from(Employee e) {
		return new EmployeeDto(e.getId(), e.getName(), e.getDepartment().getId(), e.getSalary(), e.getHireDate());
	}
}
