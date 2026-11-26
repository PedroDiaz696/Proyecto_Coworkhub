package com.campuslands.coworkhub.presentation.dto.response;

import com.campuslands.coworkhub.persistence.enums.Role;

public record ProfileResponse(String usuario, Role rol, Long miembroId) {
}
