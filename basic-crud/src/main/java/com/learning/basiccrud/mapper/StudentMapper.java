package com.learning.basiccrud.mapper;

import org.springframework.stereotype.Component;

import com.learning.basiccrud.dto.CreateStudentRequest;
import com.learning.basiccrud.dto.StudentResponse;
import com.learning.basiccrud.entity.Student;

@Component(value = "studentMapper")
public class StudentMapper implements IEntityMapper<Student, CreateStudentRequest, StudentResponse> {

	@Override
	public Student toEntity(CreateStudentRequest r) {
		return new Student(r.name(), r.email(), r.age(), r.course());
	}

	@Override
	public StudentResponse toResponse(Student e) {
		return new StudentResponse(e.getId(), e.getName(), e.getEmail(), e.getAge(), e.getCourse(), e.getCreatedAt(),
				e.getUpdatedAt());
	}

}
