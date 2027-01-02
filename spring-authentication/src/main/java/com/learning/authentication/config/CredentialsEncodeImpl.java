package com.learning.authentication.config;

import java.util.Objects;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import lombok.AllArgsConstructor;

@Component
@AllArgsConstructor
public class CredentialsEncodeImpl implements ICredentialsEncoder {

	private final PasswordEncoder passwordEncoder;

	@Override
	public String encode(CharSequence rawPassword) {
		return passwordEncoder.encode(rawPassword);
	}

	@Override
	public boolean verify(CharSequence rawPassword, String encodedPassword) {
		if (!StringUtils.hasText(rawPassword) || !StringUtils.hasText(encodedPassword)) {
			return false;
		}
		return passwordEncoder.matches(rawPassword, encodedPassword);
	}

}
