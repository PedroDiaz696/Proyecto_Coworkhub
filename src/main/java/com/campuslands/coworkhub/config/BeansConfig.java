package com.campuslands.coworkhub.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.ZoneId;

@Configuration //aqui se declaran objetos que Spring debe crear
public class BeansConfig {

    //Value lee un dato de application.properties
    @Bean
    public Clock clock(@Value("${coworkhub.timezone}") String timezone) {
        return Clock.system(ZoneId.of(timezone)); //reloj que se inyecta para saber la hora actual
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
