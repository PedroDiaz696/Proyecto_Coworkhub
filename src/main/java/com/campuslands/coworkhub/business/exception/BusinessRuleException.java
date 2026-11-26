package com.campuslands.coworkhub.business.exception;

//se lanza cuando se rompe una regla de negocio o hay un duplicado. responde 409
public class BusinessRuleException extends RuntimeException {

    private final String code;

    public BusinessRuleException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
