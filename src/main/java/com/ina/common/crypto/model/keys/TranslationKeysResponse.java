package com.ina.common.crypto.model.keys;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.ina.common.model.CommonResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TranslationKeysResponse extends CommonResponse {

    /**
     *
     */
    private static final long serialVersionUID = 9104443031942260805L;

    private KeysMetadataResponse pinKey;

    private KeysMetadataResponse dataEncKey;

    private KeysMetadataResponse macKey;

}
