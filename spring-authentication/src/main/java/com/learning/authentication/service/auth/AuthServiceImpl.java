package com.learning.authentication.service.auth;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import com.learning.authentication.config.ICredentialsEncoder;
import com.learning.authentication.dto.UserRegisterRequestDto;
import com.learning.authentication.entity.User;
import com.learning.authentication.exception.EmailAlreadyExistsException;
import com.learning.authentication.repository.UserRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AuthServiceImpl implements IAuthService {

	private final UserRepository userRepository;

	private final ICredentialsEncoder iCredentialsEncoder;

	@Override
	public void registerUser(UserRegisterRequestDto registerRequestDto) {
		String email = registerRequestDto.email();
		String name = registerRequestDto.name();
		if (userRepository.findByEmail(email).isPresent()) {
			throw new EmailAlreadyExistsException(email);
		}
		String encodedPassword = iCredentialsEncoder.encode(registerRequestDto.password());
		User user = new User(email, encodedPassword, name);
		userRepository.save(user);
	}

	@Override
	public boolean verifyUser(String email, String rawPassword) {
		User user = userRepository.findByEmail(email)
			.orElseThrow(() -> new BadCredentialsException("Email or Password is invalid"));
		return iCredentialsEncoder.verify(rawPassword, user.getPassword());
	}

}
