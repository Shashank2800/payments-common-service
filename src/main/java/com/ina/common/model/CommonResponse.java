package com.ina.common.model;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@JsonInclude(Include.NON_NULL)
public class CommonResponse implements Serializable {

    /**
     *
     */
    private static final long serialVersionUID = 7620879421206671423L;

    private ApiOutContext apiOutContext;

}
