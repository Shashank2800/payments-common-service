package com.ina.common.crypto.model.keys;

import com.ina.common.model.Request;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class IPEKGenerationRequest extends Request {

    /**
     *
     */
    private static final long serialVersionUID = 9104443031942260805L;

    private String bdk_lmk;

    private String iksn;

    private String tk;

    private String use_mode;

    private String algo;

}
