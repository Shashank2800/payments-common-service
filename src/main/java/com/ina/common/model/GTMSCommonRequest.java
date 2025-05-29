package com.ina.common.model;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.core.annotation.Order;
import org.springframework.validation.annotation.Validated;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

@Validated
@Data
public class GTMSCommonRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 9109043031231183075L;

    @NotNull(message = "id cannot be null")
    @Order(1)
    UUID id;
}
