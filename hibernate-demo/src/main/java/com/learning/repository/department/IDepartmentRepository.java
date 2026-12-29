package com.learning.repository.department;

import java.util.List;
import java.util.Optional;

import com.learning.entity.Department;
import com.learning.entity.Student;
import com.learning.repository.common.IBaseRepository;

public interface IDepartmentRepository extends IBaseRepository {

	void save(Department department);

	Optional<Department> findById(Long id);

	Optional<List<Department>> findAll();

	Optional<List<Student>> findAllStudentsFromDepartment(Long id);

}
