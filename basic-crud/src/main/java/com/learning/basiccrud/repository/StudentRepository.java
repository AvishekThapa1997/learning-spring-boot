package com.learning.basiccrud.repository;

import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

import com.learning.basiccrud.entity.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {

	Optional<Student> findByEmailAndIsDeletedFalse(String email);

	// Optional<Student> findByIdAndIsDeletedTrue(Long id);

	Optional<Student> findByIdAndIsDeletedIsTrue(Long id); // Same as
															// findByIdAndIsDeletedTrue

	Optional<Student> findByIdAndIsDeletedIsFalse(Long id);

	Optional<Student> findByIdAndIsDeleted(Long id, boolean isDeleted);

	Slice<Student> findAllByIsDeletedIsFalseOrderById(Pageable pageable);

}
