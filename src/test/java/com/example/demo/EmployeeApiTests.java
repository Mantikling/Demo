package com.example.demo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class EmployeeApiTests {

	@Autowired
	MockMvc mvc;

	@Test
	void departmentAndEmployeeCrud() throws Exception {
		mvc.perform(post("/api/departments").contentType(MediaType.APPLICATION_JSON)
				.content("{\"deptName\":\"Engineering\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.deptName").value("Engineering"));

		mvc.perform(get("/api/departments")).andExpect(status().isOk());
		Long deptId = 1L;

		mvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Ann\",\"deptId\":" + deptId + ",\"salary\":5000,\"hireDate\":\"2024-01-15\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.deptId").value(deptId));

		mvc.perform(get("/api/employees?deptId=" + deptId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].name").value("Ann"));

		mvc.perform(delete("/api/departments/" + deptId)).andExpect(status().isConflict());
		mvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"\",\"deptId\":1,\"salary\":1,\"hireDate\":\"2024-01-15\"}"))
				.andExpect(status().isBadRequest());
		mvc.perform(get("/api/employees/999")).andExpect(status().isNotFound());
	}
}
