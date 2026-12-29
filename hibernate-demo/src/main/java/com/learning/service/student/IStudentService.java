package com.learning.service.student;

import java.util.List;

import com.learning.entity.Student;
import com.learning.entity.StudentProfile;

public interface IStudentService {

	void save(Student student);

	void save(Student student, StudentProfile profile);

	Student findById(Long id);

	Student remove(Long id);

	void update(Student student);

	void saveAll(List<Student> students);

}