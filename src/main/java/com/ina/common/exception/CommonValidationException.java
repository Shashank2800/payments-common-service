package com.ina.common.exception;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommonValidationException extends RuntimeException {

    private final String inputRefId;
    private final String code;
    private final String message;
    private final String addMessage;

    /**
     *
     */
    private static final long serialVersionUID = -6464779768201049682L;

    public CommonValidationException(String inputRefId, String code) {
        this.inputRefId = inputRefId;
        this.code = code;
        this.message = null;
        this.addMessage = null;
    }

    public CommonValidationException(String inputRefId, String code, Throwable t) {
        super(code, t);
        this.inputRefId = inputRefId;
        this.code = code;
        this.message = null;
        this.addMessage = null;
    }

    public CommonValidationException(String inputRefId, String code, String message, Throwable t) {
        super(message, t);
        this.inputRefId = inputRefId;
        this.code = code;
        this.message = message;
        this.addMessage = null;
    }

    public CommonValidationException(String inputRefId, String code, String message, String addMessage, Throwable t) {
        super(message, t);
        this.inputRefId = inputRefId;
        this.code = code;
        this.message = message;
        this.addMessage = addMessage;
    }
}
