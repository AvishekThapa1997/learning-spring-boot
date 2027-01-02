package com.learning.authentication.service.auth;

import com.learning.authentication.dto.UserRegisterRequestDto;

public interface IAuthService {

	void registerUser(UserRegisterRequestDto registerRequestDto);

	boolean verifyUser(String email, String rawPassword);

}
