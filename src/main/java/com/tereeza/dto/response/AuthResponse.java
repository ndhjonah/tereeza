package com.tereeza.dto.response;

public record AuthResponse(String token, UserView user) {
}
