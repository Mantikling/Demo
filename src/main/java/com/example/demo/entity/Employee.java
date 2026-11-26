package com.example.demo.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "employees")
public class Employee {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "emp_id")
	private Long id;

	@Column(nullable = false)
	private String name;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "dept_id", nullable = false)
	private Department department;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal salary;

	@Column(name = "hire_date", nullable = false)
	private LocalDate hireDate;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public Department getDepartment() { return department; }
	public void setDepartment(Department department) { this.department = department; }
	public BigDecimal getSalary() { return salary; }
	public void setSalary(BigDecimal salary) { this.salary = salary; }
	public LocalDate getHireDate() { return hireDate; }
	public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }
}
