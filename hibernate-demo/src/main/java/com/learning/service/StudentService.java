package com.learning.service;

import org.springframework.stereotype.Service;

import com.learning.entity.Student;
import com.learning.exception.StudentNotFoundException;
import com.learning.repository.IStudentRepository;

import jakarta.transaction.Transactional;

@Service
public class StudentService {

	private final IStudentRepository studentRepository;

	public StudentService(IStudentRepository studentRepository) {
		this.studentRepository = studentRepository;
	}

	@Transactional
	public void save(Student student) {
		studentRepository.save(student);
	}

	@Transactional
	public Student findById(Long id) {
		Student student = studentRepository.findById(id)
				.orElseThrow(() -> new StudentNotFoundException(id));
		if (student.getSkills() != null) {
			student.getSkills().size();
		}
		return student;
	}

	@Transactional
	public Student remove(Long id) {
		return studentRepository.remove(id).orElseThrow(() -> new StudentNotFoundException(id));
	}

	@Transactional
	public void update(Student student) {
		studentRepository.update(student);
	}

}
