package com.learning.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.learning.entity.Student;
import com.learning.exception.StudentNotFoundException;
import com.learning.repository.IStudentRepository;

import jakarta.transaction.Transactional;

@Service
public class StudentServiceImpl implements IStudentService {

	private final IStudentRepository studentRepository;

	public StudentServiceImpl(IStudentRepository studentRepository) {
		this.studentRepository = studentRepository;
	}

	/**
	 * (non-Javadoc)
	 * @see com.learning.service.IStudentService#save(com.learning.entity.Student)
	 */
	@Override
	@Transactional
	public void save(Student student) {
		studentRepository.save(student);
		student.setEmail("student_52@yopmail.com");
	}

	/**
	 * (non-Javadoc)
	 * @see com.learning.service.IStudentService#findById(java.lang.Long)
	 */
	@Override
	@Transactional
	public Student findById(Long id) {
		return studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
	}

	/**
	 * (non-Javadoc)
	 * @see com.learning.service.IStudentService#remove(java.lang.Long)
	 */
	@Override
	@Transactional
	public Student remove(Long id) {
		return studentRepository.remove(id).orElseThrow(() -> new StudentNotFoundException(id));
	}

	/**
	 * (non-Javadoc)
	 * @see com.learning.service.IStudentService#update(com.learning.entity.Student)
	 */
	@Override
	@Transactional
	public void update(Student student) {
		studentRepository.update(student);
	}

	/**
	 * (non-Javadoc)
	 * @see com.learning.service.IStudentService#saveAll(java.util.List)
	 */
	@Override
	@Transactional
	public void saveAll(List<Student> students) {
		int counter = 0;
		for (Student student : students) {
			studentRepository.save(student);
			++counter;
			if (counter % 100 == 0) {
				studentRepository.flush();
				studentRepository.clear();
			}
		}
	}

}
