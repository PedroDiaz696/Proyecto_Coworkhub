package com.campuslands.coworkhub.presentation.exception;

import com.campuslands.coworkhub.business.exception.BusinessRuleException;
import com.campuslands.coworkhub.business.exception.InvalidRequestException;
import com.campuslands.coworkhub.business.exception.ResourceNotFoundException;
import com.campuslands.coworkhub.presentation.dto.response.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.stream.Collectors;

//atrapa las excepciones de toda la app y responde siempre con el mismo cuerpo
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final Clock clock;

    public GlobalExceptionHandler(Clock clock) {
        this.clock = clock;
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<Object> business(BusinessRuleException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), ex.getCode());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Object> notFound(ResourceNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), "NO_ENCONTRADO");
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<Object> invalid(InvalidRequestException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), "VALIDACION");
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Object> unauthorized(AuthenticationException ex) {
        String message = ex instanceof BadCredentialsException ? ex.getMessage()
                : "Se requiere un token valido y vigente";
        return build(HttpStatus.UNAUTHORIZED, message, "NO_AUTENTICADO");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Object> forbidden(AccessDeniedException ex) {
        return build(HttpStatus.FORBIDDEN, "No tiene permiso para realizar esta accion", "ACCESO_DENEGADO");
    }

    //respaldo por si la base rechaza un duplicado o un dato en uso
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> integrity(DataIntegrityViolationException ex) {
        return build(HttpStatus.CONFLICT, "El dato esta duplicado o en uso", "CONFLICTO");
    }

    @ExceptionHandler(ConcurrencyFailureException.class)
    public ResponseEntity<Object> concurrency(ConcurrencyFailureException ex) {
        return build(HttpStatus.CONFLICT, "Otra solicitud estaba modificando los datos, intente de nuevo", "CONFLICTO");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> unexpected(Exception ex) {
        log.error("Error inesperado", ex); //el detalle queda en consola, no se envia al cliente
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrio un error inesperado", "ERROR_INTERNO");
    }

    //errores de Valid: junta los mensajes de cada campo
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers, HttpStatusCode status,
                                                                  WebRequest request) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return build(status, message, "VALIDACION");
    }

    //resto de errores de Spring: JSON roto, ruta inexistente, metodo no permitido
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                             HttpStatusCode status, WebRequest request) {
        if (status.value() == 404) {
            return build(status, "La ruta no existe", "NO_ENCONTRADO");
        }
        if (status.value() == 405) {
            return build(status, "Metodo no permitido en esta ruta", "METODO_NO_PERMITIDO");
        }
        if (status.is5xxServerError()) {
            return build(status, "Ocurrio un error inesperado", "ERROR_INTERNO");
        }
        return build(status, "La solicitud tiene datos faltantes o con formato invalido", "VALIDACION");
    }

    private ResponseEntity<Object> build(HttpStatusCode status, String message, String code) {
        String timestamp = Instant.now(clock).truncatedTo(ChronoUnit.SECONDS).toString();
        return ResponseEntity.status(status).body(new ErrorResponse(message, code, timestamp));
    }
}
