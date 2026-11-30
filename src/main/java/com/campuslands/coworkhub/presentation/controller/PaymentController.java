package com.campuslands.coworkhub.presentation.controller;

import com.campuslands.coworkhub.business.service.PaymentService;
import com.campuslands.coworkhub.presentation.dto.request.PaymentRequest;
import com.campuslands.coworkhub.presentation.dto.response.PaymentResponse;
import com.campuslands.coworkhub.presentation.dto.response.PaymentSummaryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Pagos", description = "Cobros de las reservas terminadas")
public class PaymentController {

    //el personal ve a cualquiera, un MEMBER solo se ve a si mismo
    private static final String STAFF_OR_SELF =
            "hasAnyRole('ADMIN','RECEPTIONIST') or @accessControl.isSelf(#id, authentication)";

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping("/reservas/{id}/pago")
    @PreAuthorize("hasRole('MEMBER') and @accessControl.ownsBooking(#id, authentication)") //solo paga el propio miembro
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Pagar una reserva completada")
    public PaymentResponse pay(@PathVariable Long id, @Valid @RequestBody PaymentRequest request) {
        return service.pay(id, request);
    }

    @GetMapping("/miembros/{id}/pagos")
    @PreAuthorize(STAFF_OR_SELF)
    @Operation(summary = "Listar los pagos de un miembro")
    public List<PaymentResponse> findByMember(@PathVariable Long id) {
        return service.findByMember(id);
    }

    @GetMapping("/miembros/{id}/pagos/resumen")
    @PreAuthorize(STAFF_OR_SELF)
    @Operation(summary = "Cantidad de pagos y total pagado por un miembro")
    public PaymentSummaryResponse summary(@PathVariable Long id) {
        return service.summary(id);
    }
}
