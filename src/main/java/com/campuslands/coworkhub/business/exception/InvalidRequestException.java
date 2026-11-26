package com.campuslands.coworkhub.business.exception;

//se lanza cuando los datos no tienen sentido. responde 400
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
