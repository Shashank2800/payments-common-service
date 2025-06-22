package com.ina.common.crypto.model.keys;

import com.ina.common.model.CommonResponse;
import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class TranslationKeysResponse extends CommonResponse {

    /**
     *
     */
    private static final long serialVersionUID = 9104443031942260805L;

    private Map<String, KeysMetadataResponse> translationKeys;

}
