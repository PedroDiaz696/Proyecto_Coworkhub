package com.campuslands.coworkhub.presentation.controller;

import com.campuslands.coworkhub.business.service.BookingService;
import com.campuslands.coworkhub.persistence.enums.BookingStatus;
import com.campuslands.coworkhub.presentation.dto.request.BookingItemRequest;
import com.campuslands.coworkhub.presentation.dto.request.BookingRequest;
import com.campuslands.coworkhub.presentation.dto.response.BookingResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reservas")
@Tag(name = "Reservas", description = "Creacion y ciclo de vida de las reservas")
public class BookingController {

    private static final String STAFF = "hasAnyRole('ADMIN','RECEPTIONIST')";
    private static final String STAFF_OR_OWNER = STAFF + " or @accessControl.ownsBooking(#id, authentication)";

    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize(STAFF + " or @accessControl.isSelf(#request.miembroId(), authentication)")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear una reserva y devolver su costo")
    public BookingResponse create(@Valid @RequestBody BookingRequest request) {
        return service.create(request);
    }

    @GetMapping("/{id}")
    @PreAuthorize(STAFF_OR_OWNER)
    @Operation(summary = "Consultar una reserva")
    public BookingResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    //un MEMBER solo puede listar con su propio miembroId
    @GetMapping
    @PreAuthorize(STAFF + " or (#salaId == null and #fecha == null and #estado == null"
            + " and @accessControl.isSelf(#miembroId, authentication))")
    @Operation(summary = "Listar por miembro, por sala y fecha, o por estado")
    public List<BookingResponse> search(@RequestParam(required = false) Long miembroId,
                                        @RequestParam(required = false) Long salaId,
                                        @RequestParam(required = false)
                                        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                                        @RequestParam(required = false) BookingStatus estado) {
        return service.search(miembroId, salaId, fecha, estado);
    }

    @PostMapping("/{id}/servicios")
    @PreAuthorize(STAFF_OR_OWNER)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Agregar un servicio a una reserva pendiente")
    public BookingResponse addService(@PathVariable Long id, @Valid @RequestBody BookingItemRequest request) {
        return service.addService(id, request);
    }

    @DeleteMapping("/{id}/servicios/{servicioId}")
    @PreAuthorize(STAFF_OR_OWNER)
    @Operation(summary = "Quitar un servicio de una reserva pendiente")
    public BookingResponse removeService(@PathVariable Long id, @PathVariable Long servicioId) {
        return service.removeService(id, servicioId);
    }

    @PostMapping("/{id}/confirmar")
    @PreAuthorize(STAFF)
    @Operation(summary = "Confirmar una reserva")
    public BookingResponse confirm(@PathVariable Long id) {
        return service.confirm(id);
    }

    @PostMapping("/{id}/cancelar")
    @PreAuthorize(STAFF_OR_OWNER)
    @Operation(summary = "Cancelar una reserva y devolver el cargo")
    public BookingResponse cancel(@PathVariable Long id) {
        return service.cancel(id);
    }

    @PostMapping("/{id}/completar")
    @PreAuthorize(STAFF)
    @Operation(summary = "Marcar una reserva como completada")
    public BookingResponse complete(@PathVariable Long id) {
        return service.complete(id);
    }
}
