package com.campuslands.coworkhub.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

//revisa la configuracion al arrancar, si esta mal la app no inicia
@Component
public class ConfigurationValidator {

    private final String secret;
    private final long expirationMinutes;

    public ConfigurationValidator(@Value("${coworkhub.jwt.secret}") String secret,
                                  @Value("${coworkhub.jwt.expiration-minutes}") long expirationMinutes) {
        this.secret = secret;
        this.expirationMinutes = expirationMinutes;
    }

    @PostConstruct //se ejecuta justo despues de crear el objeto
    void validate() {
        if (secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("coworkhub.jwt.secret debe tener al menos 32 caracteres");
        }
        if (expirationMinutes <= 0) {
            throw new IllegalStateException("coworkhub.jwt.expiration-minutes debe ser mayor que 0");
        }
    }
}
