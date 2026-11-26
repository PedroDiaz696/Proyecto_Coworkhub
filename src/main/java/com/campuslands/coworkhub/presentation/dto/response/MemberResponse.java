package com.campuslands.coworkhub.presentation.dto.response;

import com.campuslands.coworkhub.persistence.enums.MemberStatus;

//nunca se devuelve la contrasena
public record MemberResponse(Long id, String documento, String nombreCompleto, String email, MemberStatus estado,
                             Long planId, String plan, String usuario) {
}
