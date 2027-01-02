package com.learning.basiccrud.dto;

import java.time.LocalDateTime;

public record StudentResponse(Long id, String name, String email, Integer age, String course, LocalDateTime createdAt,
		LocalDateTime updatedAt) {

}
