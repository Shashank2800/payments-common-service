package com.ina.common.crypto.model.keys;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.ina.common.model.Request;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FetchSPOSAuthKeyRequest extends Request {

    /**
     *
     */
    private static final long serialVersionUID = 9104443031942260805L;

    @NotBlank(message = "key to be fetched should not be blank.")
    private String authKeyType;

}
