package com.example.demo.controller;

import com.example.demo.dto.EmployeeDto;
import com.example.demo.entity.Employee;
import com.example.demo.repository.DepartmentRepository;
import com.example.demo.repository.EmployeeRepository;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/employees")
@Transactional
public class EmployeeController {

	private final EmployeeRepository employees;
	private final DepartmentRepository departments;

	public EmployeeController(EmployeeRepository employees, DepartmentRepository departments) {
		this.employees = employees;
		this.departments = departments;
	}

	@GetMapping
	public List<EmployeeDto> list(@RequestParam(required = false) Long deptId) {
		List<Employee> result = deptId == null ? employees.findAll() : employees.findByDepartmentId(deptId);
		return result.stream().map(EmployeeDto::from).toList();
	}

	@GetMapping("/{id}")
	public EmployeeDto get(@PathVariable Long id) {
		return EmployeeDto.from(find(id));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public EmployeeDto create(@Valid @RequestBody EmployeeDto dto) {
		return EmployeeDto.from(employees.save(apply(new Employee(), dto)));
	}

	@PutMapping("/{id}")
	public EmployeeDto update(@PathVariable Long id, @Valid @RequestBody EmployeeDto dto) {
		return EmployeeDto.from(employees.save(apply(find(id), dto)));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		employees.delete(find(id));
	}

	private Employee apply(Employee e, EmployeeDto dto) {
		e.setName(dto.name());
		e.setSalary(dto.salary());
		e.setHireDate(dto.hireDate());
		e.setDepartment(departments.findById(dto.deptId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown deptId")));
		return e;
	}

	private Employee find(Long id) {
		return employees.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
	}
}
