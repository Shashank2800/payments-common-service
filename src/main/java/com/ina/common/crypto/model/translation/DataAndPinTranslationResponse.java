package com.ina.common.crypto.model.translation;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import org.springframework.validation.annotation.Validated;

import java.io.Serializable;

@Getter
@Setter
@Validated
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DataAndPinTranslationResponse {

    private String encryptedTrack2Data;

    private String translatedPinData;

}
