package com.learning.service.student;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.learning.entity.Department;
import com.learning.entity.Student;
import com.learning.entity.StudentProfile;
import com.learning.exception.StudentNotFoundException;
import com.learning.repository.student.IStudentRepository;

import jakarta.transaction.Transactional;

@Service
public class StudentServiceImpl implements IStudentService {

	private final IStudentRepository studentRepository;

	public StudentServiceImpl(IStudentRepository studentRepository) {
		this.studentRepository = studentRepository;
	}

	/**
	 * (non-Javadoc)
	 * @see com.learning.service.student.IStudentService#save(com.learning.entity.Student)
	 */
	@Override
	@Transactional
	public void save(Student student) {
		studentRepository.save(student);
	}

	/**
	 * (non-Javadoc)
	 * @see com.learning.service.student.IStudentService#findById(java.lang.Long)
	 */
	@Override
	@Transactional
	public Student findById(Long id) {
		return studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
	}

	@Override
	@Transactional
	public Optional<Department> findDepartmentByStudentId(Long studentId) {
		return studentRepository.findDepartmentByStudentId(studentId);
	}

	@Override
	@Transactional
	public Set<String> findSkillsByStudentId(Long studentId) {
		return studentRepository.findSkillsByStudentId(studentId);
	}

	/**
	 * (non-Javadoc)
	 * @see com.learning.service.student.IStudentService#remove(java.lang.Long)
	 */
	@Override
	@Transactional
	public void remove(Long id) {
		studentRepository.findById(id)
			.ifPresentOrElse(studentRepository::remove, () -> new StudentNotFoundException(id));
	}

	/**
	 * (non-Javadoc)
	 * @see com.learning.service.student.IStudentService#update(com.learning.entity.Student)
	 */
	@Override
	@Transactional
	public void update(Student student) {
		studentRepository.update(student);
	}

	/**
	 * (non-Javadoc)
	 * @see com.learning.service.student.IStudentService#saveAll(java.util.List)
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

	@Override
	@Transactional
	public void save(Student student, StudentProfile profile) {
		student.addProfile(profile);
		studentRepository.save(student);
	}

	@Override
	@Transactional
	public List<Student> findAll() {
		return studentRepository.findAll().orElse(List.of());
	}

}
