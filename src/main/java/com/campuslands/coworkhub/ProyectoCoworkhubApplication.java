package com.campuslands.coworkhub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.nio.charset.StandardCharsets;

@SpringBootApplication //arranca Spring y escanea las clases de este paquete y sus subpaquetes
public class ProyectoCoworkhubApplication {

    public static void main(String[] args) {
        fixWindowsTempFolder();
        SpringApplication.run(ProyectoCoworkhubApplication.class, args);
    }

    //en Windows el servidor web no arranca si la carpeta del usuario tiene tildes o la letra ñ
    //en ese caso se usa la carpeta temporal del sistema
    private static void fixWindowsTempFolder() {
        String systemRoot = System.getenv("SystemRoot"); //solo existe en Windows
        String property = "jdk.net.unixdomain.tmpdir";
        boolean plainHome = StandardCharsets.US_ASCII.newEncoder().canEncode(System.getProperty("user.home"));
        if (systemRoot != null && !plainHome && System.getProperty(property) == null) {
            System.setProperty(property, systemRoot + "\\Temp");
        }
    }

}
