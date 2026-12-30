package com.learning.repository.department;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.learning.entity.Department;
import com.learning.repository.common.BaseRepository;

@Repository
public class DepartmentRepositoryImpl extends BaseRepository<Department, Long> implements IDepartmentRepository {

	@Override
	public Optional<Department> findById(Long id) {
		return findById(id, Department.class);
	}

	@Override
	public List<Department> findAll() {
		return findAll(Department.class);
	}

}
