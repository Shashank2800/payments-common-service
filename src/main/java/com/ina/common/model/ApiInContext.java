package com.ina.common.model;

import java.io.Serializable;

import org.springframework.core.annotation.Order;
import org.springframework.validation.annotation.Validated;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Validated
@JsonInclude(Include.NON_NULL)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApiInContext implements Serializable {

    /**
     *
     */
    private static final long serialVersionUID = 128704355051844063L;

    @Order(1)
    @NotBlank(message = "inputRefId cannot be null or empty")
    private String inputRefId;
    @Order(2)
    @NotBlank(message = "timeStamp cannot be null or empty")
    private String timeStamp;

}
