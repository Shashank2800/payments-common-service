package com.ina.common.model;

import org.springframework.core.annotation.Order;
import org.springframework.validation.annotation.Validated;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Validated
@JsonInclude(Include.NON_NULL)
public class CommonRequest extends Request {

    @Order(2)
    @NotNull(message = "deviceMetadata cannot be null")
    @Valid
    private DeviceMetadata deviceMetadata;


}
