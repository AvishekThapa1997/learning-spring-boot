package com.learning.basiccrud.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learning.basiccrud.dto.CreateStudentRequest;
import com.learning.basiccrud.dto.PaginatedDto;
import com.learning.basiccrud.dto.StudentResponse;
import com.learning.basiccrud.entity.Student;
import com.learning.basiccrud.mapper.IEntityMapper;
import com.learning.basiccrud.repository.StudentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class StudentServiceImpl implements IStudentService {

	private final StudentRepository studentRepository;

	private final IEntityMapper<Student, CreateStudentRequest, StudentResponse> studentMapper;

	private final int STUDENT_PAGE_SIZE = 10;

	@Override
	@Transactional
	public StudentResponse createStudent(CreateStudentRequest request) {
		Student student = studentMapper.toEntity(request);
		Student saved = studentRepository.save(student);
		return studentMapper.toResponse(saved);
	}

	@Override
	public StudentResponse getStudentById(Long id) {
		return studentRepository.findByIdAndIsDeletedIsFalse(id)
			.map(studentMapper::toResponse)
			.orElseThrow(() -> new RuntimeException("Test Exception"));
	}

	@Override
	public PaginatedDto<StudentResponse> getAllStudents(int pageNumber) {
		Pageable pageable = PageRequest.of(pageNumber, STUDENT_PAGE_SIZE);
		Slice<StudentResponse> slice = studentRepository.findAllByIsDeletedIsFalseOrderById(pageable)
			.map(studentMapper::toResponse);
		return new PaginatedDto<>(slice.getContent(), slice.getNumber(), slice.getNumberOfElements(), slice.hasNext(),
				slice.hasPrevious());
	}

	@Override
	public void deleteStudent(Long id) {
		Student student = studentRepository.findByIdAndIsDeletedIsFalse(id).get();
		student.setDeleted(true);
	}

}
