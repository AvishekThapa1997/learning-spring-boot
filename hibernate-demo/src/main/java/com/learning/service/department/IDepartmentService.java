package com.learning.service.department;

import java.util.List;

import com.learning.entity.Department;
import com.learning.entity.Student;

public interface IDepartmentService {

	void save(Department department);

	void save(Department department, List<Student> students);

	Department findById(Long id);

	Department findByStudentId(Long studentId);

	List<Department> findAll();

}
