package com.learning.repository.student;

import java.util.Optional;
import java.util.Set;

import com.learning.entity.Department;
import com.learning.entity.Student;
import com.learning.repository.common.ICrudRepository;

public interface IStudentRepository extends ICrudRepository<Student, Long> {

	Optional<Department> findDepartmentByStudentId(Long studentId);

	Set<String> findSkillsByStudentId(Long studentId);

	void update(Student student);

}