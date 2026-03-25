package com.mathmate.app.api.auth;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mathmate.app.config.JwtProperties;
import com.mathmate.app.security.JwtService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthenticationManager authenticationManager;
	private final UserDetailsService userDetailsService;
	private final JwtService jwtService;
	private final JwtProperties jwtProperties;

	public AuthController(
			AuthenticationManager authenticationManager,
			UserDetailsService userDetailsService,
			JwtService jwtService,
			JwtProperties jwtProperties
	) {
		this.authenticationManager = authenticationManager;
		this.userDetailsService = userDetailsService;
		this.jwtService = jwtService;
		this.jwtProperties = jwtProperties;
	}

	@PostMapping("/login")
	public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest body) {
		authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(body.username(), body.password())
		);
		UserDetails user = userDetailsService.loadUserByUsername(body.username());
		String token = jwtService.generateToken(user);
		return ResponseEntity.ok(new TokenResponse(token, "Bearer", jwtProperties.expirationMs()));
	}
}
