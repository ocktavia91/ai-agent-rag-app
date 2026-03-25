package com.mathmate.app.api.auth;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class SecurityExceptionAdvice {

	@ExceptionHandler(BadCredentialsException.class)
	public ResponseEntity<Void> badCredentials() {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
	}
}
