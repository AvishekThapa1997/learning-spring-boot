package com.learning.repository.student;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.learning.entity.Student;

public interface JpaIStudentRepository extends JpaRepository<Student, Long> {

	Optional<Student> findByEmail(String email);

	@EntityGraph(attributePaths = { "skills" })
	Optional<List<Student>> findAllByDepartmentId(Long id);

	@Query("SELECT sk FROM Student s JOIN s.skills sk WHERE s.id = :id")
	Optional<Set<String>> findSkillsByStudentId(Long id);

}
