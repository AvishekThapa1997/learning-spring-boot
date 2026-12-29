package com.learning.service.student;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.learning.entity.Department;
import com.learning.entity.Student;
import com.learning.entity.StudentProfile;

public interface IStudentService {

	void save(Student student);

	void save(Student student, StudentProfile profile);

	Student findById(Long id);

	Optional<Department> findDepartmentByStudentId(Long studentId);

	Set<String> findSkillsByStudentId(Long studentId);

	Student remove(Long id);

	void update(Student student);

	void saveAll(List<Student> students);

	List<Student> findAll();

}