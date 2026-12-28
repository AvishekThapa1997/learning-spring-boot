package com.learning.service.department;

import java.util.List;

import com.learning.entity.Department;

public interface IDepartmentService {

	void save(Department department);

	Department findById(Long id);

	List<Department> findAll();

}
