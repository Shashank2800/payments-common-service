package com.ina.common.model;

import lombok.Data;
import org.springframework.core.annotation.Order;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

@Data
public class GTMSCommonRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 9109043031231183075L;

    @Order(1)
    UUID id;
}
