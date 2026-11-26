package com.campuslands.coworkhub.business.exception;

//se lanza cuando algo no existe. responde 404
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, Long id) {
        super("No existe " + resource + " con id " + id);
    }
}
