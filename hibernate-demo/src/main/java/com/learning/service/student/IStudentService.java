package com.learning.service.student;

import java.util.List;

import com.learning.entity.Student;

public interface IStudentService {

	void save(Student student);

	Student findById(Long id);

	Student remove(Long id);

	void update(Student student);

	void saveAll(List<Student> students);

}