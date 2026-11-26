package com.campuslands.coworkhub.presentation.controller;

import com.campuslands.coworkhub.business.service.LocationService;
import com.campuslands.coworkhub.presentation.dto.request.LocationRequest;
import com.campuslands.coworkhub.presentation.dto.response.LocationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/sedes")
@Tag(name = "Sedes", description = "Catalogo de sedes")
public class LocationController {

    private final LocationService service;

    public LocationController(LocationService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar sedes")
    public List<LocationResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar una sede")
    public LocationResponse findById(@PathVariable Long id) { //PathVariable toma el id de la ruta
        return service.findById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')") //solo el ADMIN puede entrar
    @ResponseStatus(HttpStatus.CREATED) //responde 201
    @Operation(summary = "Crear sede")
    public LocationResponse create(@Valid @RequestBody LocationRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar sede")
    public LocationResponse update(@PathVariable Long id, @Valid @RequestBody LocationRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar sede")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
