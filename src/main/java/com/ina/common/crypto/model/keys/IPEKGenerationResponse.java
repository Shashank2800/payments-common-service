package com.ina.common.crypto.model.keys;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import org.springframework.validation.annotation.Validated;

import java.io.Serializable;

@Getter
@Setter
@Validated
@JsonInclude(JsonInclude.Include.NON_NULL)
public class IPEKGenerationResponse implements Serializable {

    /**
     *
     */
    private static final long serialVersionUID = 9104443031942260805L;

    private String status;

    private String detail;

    private String ipek_lmk;

    private String kcv;

    private String ipek_tk;

}
