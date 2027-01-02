package com.learning.basiccrud.service;

import com.learning.basiccrud.dto.CreateStudentRequest;
import com.learning.basiccrud.dto.PaginatedDto;
import com.learning.basiccrud.dto.StudentResponse;

public interface IStudentService {

	StudentResponse createStudent(CreateStudentRequest request);

	StudentResponse getStudentById(Long id);

	void deleteStudent(Long id);

	PaginatedDto<StudentResponse> getAllStudents(int pageNumber);

}
