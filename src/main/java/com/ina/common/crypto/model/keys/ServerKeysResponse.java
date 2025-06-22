package com.ina.common.crypto.model.keys;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.ina.common.model.CommonResponse;
import lombok.Getter;
import lombok.Setter;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Getter
@Setter
@Validated
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ServerKeysResponse extends CommonResponse {

    List<BDKKeyResponse> serverKeys;

}
