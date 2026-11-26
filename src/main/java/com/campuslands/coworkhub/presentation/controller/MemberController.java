package com.campuslands.coworkhub.presentation.controller;

import com.campuslands.coworkhub.business.service.MemberService;
import com.campuslands.coworkhub.persistence.enums.MemberStatus;
import com.campuslands.coworkhub.presentation.dto.request.MemberCreateRequest;
import com.campuslands.coworkhub.presentation.dto.request.MemberUpdateRequest;
import com.campuslands.coworkhub.presentation.dto.response.ConsumptionResponse;
import com.campuslands.coworkhub.presentation.dto.response.MemberResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/miembros")
@Tag(name = "Miembros", description = "Clientes del coworking y su consumo")
public class MemberController {

    private static final String STAFF = "hasAnyRole('ADMIN','RECEPTIONIST')";
    //el personal ve a cualquiera, un MEMBER solo se ve a si mismo
    private static final String STAFF_OR_SELF = STAFF + " or @accessControl.isSelf(#id, authentication)";

    private final MemberService service;

    public MemberController(MemberService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize(STAFF)
    @Operation(summary = "Listar miembros con filtros opcionales")
    public List<MemberResponse> search(@RequestParam(required = false) String nombre,
                                       @RequestParam(required = false) MemberStatus estado) {
        return service.search(nombre, estado);
    }

    @GetMapping("/{id}")
    @PreAuthorize(STAFF_OR_SELF)
    @Operation(summary = "Consultar un miembro")
    public MemberResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @PreAuthorize(STAFF)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar un miembro con su cuenta")
    public MemberResponse register(@Valid @RequestBody MemberCreateRequest request) {
        return service.register(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize(STAFF)
    @Operation(summary = "Actualizar nombre, email y plan")
    public MemberResponse update(@PathVariable Long id, @Valid @RequestBody MemberUpdateRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/suspender") //PATCH cambia solo una parte del recurso
    @PreAuthorize(STAFF)
    @Operation(summary = "Suspender un miembro")
    public MemberResponse suspend(@PathVariable Long id) {
        return service.changeStatus(id, MemberStatus.SUSPENDED);
    }

    @PatchMapping("/{id}/activar")
    @PreAuthorize(STAFF)
    @Operation(summary = "Reactivar un miembro")
    public MemberResponse activate(@PathVariable Long id) {
        return service.changeStatus(id, MemberStatus.ACTIVE);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize(STAFF)
    @Operation(summary = "Eliminar un miembro sin reservas")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @GetMapping("/{id}/consumo")
    @PreAuthorize(STAFF_OR_SELF)
    @Operation(summary = "Consumo mensual de horas, formato del mes yyyy-MM")
    public ConsumptionResponse consumption(@PathVariable Long id,
                                           @RequestParam(required = false)
                                           @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes) {
        return service.consumption(id, mes);
    }
}
