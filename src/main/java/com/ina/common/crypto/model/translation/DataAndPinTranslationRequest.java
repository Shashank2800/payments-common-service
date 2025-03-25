package com.ina.common.crypto.model.translation;

import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class DataAndPinTranslationRequest implements Serializable {

    /**
     *
     */
    private static final long serialVersionUID = 9104443031942260805L;

    private String track2Data;

    private String track2Ksn;

    private String pinBlock;

    private String pinKsn;

    private String acquireId;

}
