package com.learning.repository.department;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.learning.entity.Department;

public interface JpaIDepartmentRepository extends JpaRepository<Department, Long> {

	List<Department> findAllByOrderById();

	@Query("SELECT d FROM Department d JOIN d.students s WHERE s.id = :studentId")
	Optional<Department> findByStudentId(Long studentId);

}
