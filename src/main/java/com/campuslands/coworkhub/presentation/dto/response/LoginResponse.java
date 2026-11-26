package com.campuslands.coworkhub.presentation.dto.response;

public record LoginResponse(String token, String tipo, long expiraEnSegundos) {
}
