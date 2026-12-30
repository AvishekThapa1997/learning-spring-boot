package com.learning.repository.student;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.learning.entity.Student;

public interface JpaIStudentRepository extends JpaRepository<Student, Long> {

	Optional<Student> findByEmail(String email);

	@EntityGraph(attributePaths = { "skills", "department", "profile" })
	List<Student> findAllByDepartmentIdOrderById(Long id);

	@Override
	@EntityGraph(attributePaths = { "skills", "department", "profile" })
	List<Student> findAll();

	// @EntityGraph(attributePaths = { "skills", "department", "profile" })
	// Page<Student> findAllByOrderById(Pageable p);

	@EntityGraph(attributePaths = { "skills", "department", "profile" })
	Slice<Student> findAllByOrderById(Pageable p);

	@Query("SELECT sk FROM Student s JOIN s.skills sk WHERE s.id = :id ORDER BY sk")
	LinkedHashSet<String> findSkillsByStudentId(Long id);

}
