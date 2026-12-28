package com.learning.service.department;

import java.util.List;

import org.springframework.stereotype.Service;

import com.learning.entity.Department;
import com.learning.repository.department.IDepartmentRepository;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

@Service
public class DepartmentServiceImpl implements IDepartmentService {

	private final IDepartmentRepository departmentRepository;

	public DepartmentServiceImpl(IDepartmentRepository departmentRepository) {
		this.departmentRepository = departmentRepository;
	}

	@Override
	@Transactional
	public void save(Department department) {
		departmentRepository.save(department);
	}

	@Override
	@Transactional
	public Department findById(Long id) {
		return departmentRepository.findById(id)
			.orElseThrow(() -> new EntityNotFoundException(String.format("Department with id: %d not found.", id)));
	}

	@Override
	@Transactional
	public List<Department> findAll() {
		return departmentRepository.findAll().orElse(List.of());
	}

}
