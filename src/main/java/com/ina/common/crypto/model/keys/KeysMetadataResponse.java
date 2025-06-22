package com.ina.common.crypto.model.keys;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.validation.annotation.Validated;

import java.io.Serializable;

@Getter
@Setter
@Validated
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
public class KeysMetadataResponse implements Serializable {

    private String data;

    private String iksn;

}
