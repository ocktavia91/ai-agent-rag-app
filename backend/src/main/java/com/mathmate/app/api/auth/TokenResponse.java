package com.mathmate.app.api.auth;

public record TokenResponse(String accessToken, String tokenType, long expiresInMs) {
}
