package com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors;

/** La entrada es válida, pero incumple una regla de negocio. */
public class BusinessRuleException extends ElectionsException {

    public BusinessRuleException(String code, String message) {
        super(ErrorType.BUSINESS_RULE, code, message);
    }
}
