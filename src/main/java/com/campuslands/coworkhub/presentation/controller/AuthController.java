package com.campuslands.coworkhub.presentation.controller;

import com.campuslands.coworkhub.business.service.AuthService;
import com.campuslands.coworkhub.presentation.dto.request.LoginRequest;
import com.campuslands.coworkhub.presentation.dto.response.LoginResponse;
import com.campuslands.coworkhub.presentation.dto.response.ProfileResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController //recibe peticiones HTTP y responde JSON
@RequestMapping("/auth") //ruta base
@Tag(name = "Autenticacion", description = "Inicio de sesion y datos del usuario")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @SecurityRequirements //en Swagger no pide token
    @Operation(summary = "Iniciar sesion y obtener el JWT")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) { //Valid revisa el DTO antes de entrar
        return authService.login(request);
    }

    @GetMapping("/perfil")
    @Operation(summary = "Datos del usuario autenticado")
    public ProfileResponse profile(Authentication authentication) {
        return authService.profile(authentication.getName());
    }
}
