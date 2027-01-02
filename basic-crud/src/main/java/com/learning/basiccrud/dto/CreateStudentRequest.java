package com.learning.basiccrud.dto;

public record CreateStudentRequest(String name, String email, Integer age, String course) {
    
}
