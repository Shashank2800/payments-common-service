package com.ina.common.crypto.model.keys;

import com.ina.common.model.Request;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

@Getter
@Setter
@Builder
@ToString
public class PinTranslationRequest implements Serializable {

    /**
     *
     */
    private static final long serialVersionUID = 9104443031942260805L;

    private String key_lmk;

    private String ksn;

    private String src_pinblk;

    private String dest_key;

    private String pan;

}
