package com.example.demo.repository;

import com.example.demo.entity.Employee;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

	List<Employee> findByDepartmentId(Long deptId);

	boolean existsByDepartmentId(Long deptId);
}
