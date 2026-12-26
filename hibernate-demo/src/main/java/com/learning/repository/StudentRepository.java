package com.learning.repository;

import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import com.learning.entity.Student;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Repository
public class StudentRepository implements IStudentRepository {

	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public void save(Student student) {
		entityManager.persist(student);
	}

	@Override
	public Optional<Student> findById(Long id) {
		return Optional.ofNullable(entityManager.find(Student.class, id));
	}

	@Override
	public Optional<Student> remove(Long id) {
		Optional<Student> student = findById(id);
		student.ifPresent(entityManager::remove);
		return student;
	}

	@Override
	public void update(Student student) {
		Optional<Student> optionalStudent = findById(student.getId());
		optionalStudent.ifPresent(dbStudent -> {
			String email = student.getEmail();
			String name = student.getName();
			Integer age = student.getAge();
			if (StringUtils.hasText(email)) {
				dbStudent.setEmail(email);
			}
			if (StringUtils.hasText(name)) {
				dbStudent.setName(name);
			}
			if (Objects.nonNull(age)) {
				dbStudent.setAge(age);
			}
		});
	}

}
