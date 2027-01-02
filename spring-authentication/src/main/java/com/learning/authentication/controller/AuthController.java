package com.learning.authentication.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.learning.authentication.dto.UserRegisterRequestDto;
import com.learning.authentication.service.auth.IAuthService;

import lombok.AllArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/auth")
@AllArgsConstructor
public class AuthController {

	private final IAuthService authService;

	@PostMapping("/register")
	public ResponseEntity<String> registerUser(@RequestBody UserRegisterRequestDto registerRequestDto) {
		authService.registerUser(registerRequestDto);
		return ResponseEntity.ok("User registered Successfully");
	}

}
