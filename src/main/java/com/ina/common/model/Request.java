package com.ina.common.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.core.annotation.Order;
import org.springframework.validation.annotation.Validated;

import java.io.Serializable;

@Getter
@Setter
@Validated
public class Request implements Serializable {

    /**
     *
     */
    private static final long serialVersionUID = 1531103991166800640L;

    @Order(1)
    @NotNull(message = "apiInContext cannot be null")
    @Valid
    private ApiInContext apiInContext;

}
