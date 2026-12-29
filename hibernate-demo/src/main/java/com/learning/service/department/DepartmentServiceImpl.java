package com.learning.service.department;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.learning.entity.Department;
import com.learning.entity.Student;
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

	@Override
	@Transactional
	public List<Student> getAllStudentFromDepartment(Long id) {
		var result = departmentRepository.getAllStudentFromDepartment(id);
		return result.filter(students -> !students.isEmpty()).orElse(List.of());
	}

	@Override
	@Transactional
	public void update(Long id) {
		Department department = findById(id);
		List<Student> students = new ArrayList<>();
		for (int i = 0; i < 10; i++) {
			Student student = new Student("Test Student " + i, "test_student" + i + "@yopmail.com", 29);
			student.setDepartment(department);
			students.add(student);
		}
		department.setStudents(students);
	}

	@Override
	public void save(Department department, List<Student> students) {
		department.addStudents(students);
	}

}
