package com.learning.repository.student;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.learning.entity.Department;
import com.learning.entity.Student;
import com.learning.repository.common.IBaseRepository;

public interface IStudentRepository extends IBaseRepository {

	void save(Student student);

	Optional<Student> findById(Long id);

	Optional<Department> findDepartmentByStudentId(Long studentId);

	Set<String> findSkillsByStudentId(Long studentId);

	Optional<Student> remove(Long id);

	void update(Student student);

	Optional<List<Student>> findAll();

}