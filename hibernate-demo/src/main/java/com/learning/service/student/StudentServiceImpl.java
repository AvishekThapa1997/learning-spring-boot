package com.learning.service.student;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.learning.entity.Address;
import com.learning.entity.Department;
import com.learning.entity.Student;
import com.learning.entity.StudentProfile;
import com.learning.exception.StudentNotFoundException;
import com.learning.repository.student.IStudentRepository;
import com.learning.repository.student.JpaIStudentRepository;

import jakarta.transaction.Transactional;

@Service
public class StudentServiceImpl implements IStudentService {

	@SuppressWarnings("unused")
	private final IStudentRepository studentRepository;

	private final JpaIStudentRepository jpaiStudentRepository;

	public StudentServiceImpl(IStudentRepository studentRepository, JpaIStudentRepository jpaiStudentRepository) {
		this.studentRepository = studentRepository;
		this.jpaiStudentRepository = jpaiStudentRepository;

	}

	/**
	 * (non-Javadoc)
	 * @see com.learning.service.student.IStudentService#save(com.learning.entity.Student)
	 */
	@Override
	@Transactional
	public void save(Student student) {
		jpaiStudentRepository.save(student);
	}

	/**
	 * (non-Javadoc)
	 * @see com.learning.service.student.IStudentService#findById(java.lang.Long)
	 */
	@Override
	@Transactional
	public Student findById(Long id) {
		return jpaiStudentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
	}

	@Override
	@Transactional
	public Set<String> findSkillsByStudentId(Long studentId) {
		return jpaiStudentRepository.findSkillsByStudentId(studentId);
	}

	/**
	 * (non-Javadoc)
	 * @see com.learning.service.student.IStudentService#remove(java.lang.Long)
	 */
	@Override
	@Transactional
	public void remove(Long id) {
		Student student = jpaiStudentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
		jpaiStudentRepository.delete(student);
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
			jpaiStudentRepository.save(student);
			++counter;
			if (counter % 100 == 0) {
				jpaiStudentRepository.flush();
				// studentRepository.clear();
			}
		}
	}

	@Override
	@Transactional
	public void save(Student student, StudentProfile profile) {
		student.addProfile(profile);
		jpaiStudentRepository.save(student);
	}

	@Override
	@Transactional
	public List<Student> findAll() {
		return jpaiStudentRepository.findAll();
	}

	/**
	 * (non-Javadoc)
	 * @see com.learning.service.student.IStudentService#update(com.learning.entity.Student)
	 */
	@Override
	@Transactional
	public void update(Student incomingStudent) {
		Student existingStudent = findById(incomingStudent.getId());
		String email = incomingStudent.getEmail();
		String name = incomingStudent.getName();
		Integer age = incomingStudent.getAge();
		Boolean isMonitor = incomingStudent.getIsMonitor();
		if (StringUtils.hasText(email)) {
			existingStudent.setEmail(email);
		}
		if (StringUtils.hasText(name)) {
			existingStudent.setName(name);
		}
		if (Objects.nonNull(age)) {
			existingStudent.setAge(age);
		}
		if (Objects.nonNull(isMonitor)) {
			existingStudent.setIsMonitor(isMonitor);
		}

		updateAddress(existingStudent.getCurrentAddress(), incomingStudent.getCurrentAddress(),
				existingStudent::setCurrentAddress);
		updateAddress(existingStudent.getPermanentAddress(), incomingStudent.getPermanentAddress(),
				existingStudent::setPermanentAddress);
		Set<String> skills = incomingStudent.getSkills();
		if (Objects.nonNull(skills) && !skills.isEmpty()) {
			existingStudent.setSkills(skills);
		}
		Department department = incomingStudent.getDepartment();
		if (Objects.nonNull(department)) {
			existingStudent.setDepartment(department);
		}
		StudentProfile studentProfile = incomingStudent.getProfile();
		if (Objects.nonNull(studentProfile)) {
			existingStudent.addProfile(studentProfile);
		}

	}

	private void updateAddress(Address existing, Address incoming, Consumer<Address> consumer) {
		if (Objects.isNull(incoming)) {
			return;
		}
		if (Objects.isNull(existing)) {
			consumer.accept(incoming);
			return;
		}
		String country = incoming.getCountry();
		String state = incoming.getState();
		if (StringUtils.hasText(country)) {
			existing.setCountry(country);
		}
		if (StringUtils.hasText(state)) {
			existing.setState(state);
		}
	}

	@Override
	@Transactional
	public List<Student> findAllByDepartmentId(Long id) {
		return jpaiStudentRepository.findAllByDepartmentIdOrderById(id);
	}

	@Override
	@Transactional
	public List<Student> findAll(Integer page) {
		Pageable pageable = PageRequest.of(page, 5);
		// Page<Student> studentPage = jpaiStudentRepository.findAllByOrderById(pageable);
		Slice<Student> studentSlice = jpaiStudentRepository.findAllByOrderById(pageable);
		return studentSlice.getContent();
	}

}
