package com.ina.common.crypto.model.translation;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

@Getter
@Setter
@Builder
@ToString
public class Track2DataDecryptionRequest implements Serializable {

    /**
     *
     */
    private static final long serialVersionUID = 9104443031942260805L;

    private String key_lmk;

    private String ksn;

    private String iv;

    private String encr_mode;

    private String encr_msg;

}
