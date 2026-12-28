package com.learning.repository.student;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import com.learning.entity.Address;
import com.learning.entity.Department;
import com.learning.entity.Student;
import com.learning.repository.common.BaseRepository;

@Repository
public class StudentRepositoryImpl extends BaseRepository implements IStudentRepository {

	@Override
	public void save(Student student) {
		entityManager.persist(student);
	}

	@Override
	public Optional<Student> findById(Long id) {
		return Optional.ofNullable(entityManager.find(Student.class, id));
	}

	@Override
	public Optional<Student> remove(Long id) {
		Optional<Student> student = findById(id);
		student.ifPresent(entityManager::remove);
		return student;
	}

	@Override
	public void update(Student incomingStudent) {
		Optional<Student> optionalStudent = findById(incomingStudent.getId());
		optionalStudent.ifPresent(existingStudent -> {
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
		});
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
			existing.setCountry(state);
		}
	}

}
