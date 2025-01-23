package com.ina.common.exception;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PartnerResponseException extends RuntimeException {

    /**
     *
     */
    private static final long serialVersionUID = 3147559780718311166L;

    private final String code;
    private final String message;
    private final String addMessage;
    
    public PartnerResponseException(String code, String message) {
    	this.code = code;
        this.message = message;
        this.addMessage = null;
    }

    public PartnerResponseException(String code, String message, String addMessage) {
    	this.code = code;
        this.message = message;
        this.addMessage = addMessage;
    }

}
