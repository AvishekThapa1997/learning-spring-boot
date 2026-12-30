package com.learning.service.department;

import java.util.List;

import org.springframework.stereotype.Service;

import com.learning.entity.Department;
import com.learning.entity.Student;
import com.learning.repository.department.IDepartmentRepository;
import com.learning.repository.department.JpaIDepartmentRepository;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

@Service
public class DepartmentServiceImpl implements IDepartmentService {

	@SuppressWarnings("unused")
	private final IDepartmentRepository departmentRepository;

	private final JpaIDepartmentRepository jpaIDepartmentRepository;

	public DepartmentServiceImpl(IDepartmentRepository departmentRepository,
			JpaIDepartmentRepository jpaIDepartmentRepository) {
		this.departmentRepository = departmentRepository;
		this.jpaIDepartmentRepository = jpaIDepartmentRepository;
	}

	@Override
	@Transactional
	public void save(Department department) {
		jpaIDepartmentRepository.save(department);
	}

	@Override
	@Transactional
	public Department findById(Long id) {
		return jpaIDepartmentRepository.findById(id)
			.orElseThrow(() -> new EntityNotFoundException(String.format("Department with id: %d not found.", id)));
	}

	@Override
	@Transactional
	public List<Department> findAll() {
		return jpaIDepartmentRepository.findAllByOrderById();
	}

	@Override
	@Transactional
	public void save(Department department, List<Student> students) {
		department.addStudents(students);
		jpaIDepartmentRepository.save(department);
	}

	@Override
	@Transactional
	public Department findByStudentId(Long studentId) {
		return jpaIDepartmentRepository.findByStudentId(studentId)
			.orElseThrow(() -> new EntityNotFoundException("Student is not associated to any department."));
	}

}
