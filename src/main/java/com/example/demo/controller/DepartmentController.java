package com.example.demo.controller;

import com.example.demo.dto.DepartmentDto;
import com.example.demo.entity.Department;
import com.example.demo.repository.DepartmentRepository;
import com.example.demo.repository.EmployeeRepository;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

	private final DepartmentRepository departments;
	private final EmployeeRepository employees;

	public DepartmentController(DepartmentRepository departments, EmployeeRepository employees) {
		this.departments = departments;
		this.employees = employees;
	}

	@GetMapping
	public List<DepartmentDto> list() {
		return departments.findAll().stream().map(DepartmentDto::from).toList();
	}

	@GetMapping("/{id}")
	public DepartmentDto get(@PathVariable Long id) {
		return DepartmentDto.from(find(id));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public DepartmentDto create(@Valid @RequestBody DepartmentDto dto) {
		Department d = new Department();
		d.setName(dto.deptName());
		return DepartmentDto.from(departments.save(d));
	}

	@PutMapping("/{id}")
	public DepartmentDto update(@PathVariable Long id, @Valid @RequestBody DepartmentDto dto) {
		Department d = find(id);
		d.setName(dto.deptName());
		return DepartmentDto.from(departments.save(d));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		Department d = find(id);
		if (employees.existsByDepartmentId(id)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Department still has employees");
		}
		departments.delete(d);
	}

	private Department find(Long id) {
		return departments.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Department not found"));
	}
}
