package com.learning.repository.department;

import java.util.List;
import java.util.Optional;

import com.learning.entity.Department;
import com.learning.entity.Student;
import com.learning.repository.common.ICrudRepository;

public interface IDepartmentRepository extends ICrudRepository<Department, Long> {

	Optional<List<Student>> findAllStudentsFromDepartment(Long id);

}
