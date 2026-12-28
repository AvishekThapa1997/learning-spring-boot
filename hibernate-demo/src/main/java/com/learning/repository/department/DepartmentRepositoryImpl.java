package com.learning.repository.department;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.learning.entity.Department;
import com.learning.repository.common.BaseRepository;

@Repository
public class DepartmentRepositoryImpl extends BaseRepository implements IDepartmentRepository {

	@Override
	public void save(Department department) {
		entityManager.persist(department);
	}

	@Override
	public Optional<Department> findById(Long id) {
		return Optional.ofNullable(entityManager.find(Department.class, id));
	}

	@Override
	public Optional<List<Department>> findAll() {
		List<Department> departments = entityManager
			.createQuery("SELECT d FROM Department d ORDER BY d.id", Department.class)
			.getResultList();
		return Optional.ofNullable(departments).filter(list -> !list.isEmpty());
	}

}
