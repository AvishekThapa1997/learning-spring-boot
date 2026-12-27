package com.learning.repository;

import java.util.Optional;

import com.learning.entity.Student;

public interface IStudentRepository extends IBaseRepository {

	void save(Student student);

	Optional<Student> findById(Long id);

	Optional<Student> remove(Long id);

	void update(Student student);

}