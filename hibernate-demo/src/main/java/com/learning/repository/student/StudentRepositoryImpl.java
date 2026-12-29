package com.learning.repository.student;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Repository;

import com.learning.entity.Student;
import com.learning.repository.common.BaseRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Repository
public class StudentRepositoryImpl extends BaseRepository<Student, Long> implements IStudentRepository {

	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public Set<String> findSkillsByStudentId(Long studentId) {
		List<String> skills = entityManager
			.createQuery("SELECT sk FROM Student s JOIN s.skills sk WHERE s.id = :studentId", String.class)
			.setParameter("studentId", studentId)
			.getResultList();
		return new LinkedHashSet<>(skills);
	}

	@Override
	public Optional<Student> findById(Long id) {
		return findById(id, Student.class);
	}

	@Override
	public Optional<List<Student>> findAll() {
		return findAll(Student.class);
	}

}
