package com.learning.authentication.config;

public interface ICredentialsEncoder {

	String encode(CharSequence rawPassword);

	boolean verify(CharSequence rawPassword, String encodedPassword);

}
