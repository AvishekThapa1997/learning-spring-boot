package com.learning.basiccrud.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.learning.basiccrud.dto.CreateStudentRequest;
import com.learning.basiccrud.dto.PaginatedDto;
import com.learning.basiccrud.dto.StudentResponse;
import com.learning.basiccrud.service.IStudentService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

	private final IStudentService studentService;

	@GetMapping
	public ResponseEntity<PaginatedDto<StudentResponse>> getAllStudents(
			@RequestParam(name = "page_number", defaultValue = "0") int pageNumber) {
		PaginatedDto<StudentResponse> paginatedDto = studentService.getAllStudents(pageNumber);
		return ResponseEntity.ok(paginatedDto);
	}

	@PostMapping
	public ResponseEntity<StudentResponse> createStudent(@RequestBody CreateStudentRequest createStudentRequest) {
		StudentResponse studentResponse = studentService.createStudent(createStudentRequest);
		return ResponseEntity.status(HttpStatus.CREATED).body(studentResponse);
	}

	@GetMapping("/{id}")
	public ResponseEntity<StudentResponse> getStudent(@PathVariable Long id) {
		StudentResponse studentResponse = studentService.getStudentById(id);
		return ResponseEntity.ok(studentResponse);

	}

	@DeleteMapping("/delete/{id}")
	public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
		studentService.deleteStudent(id);
		return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
	}

}
