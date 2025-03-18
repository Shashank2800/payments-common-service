package com.ina.common.crypto.model.keys;

import com.ina.common.model.Request;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class TransportKeyRequest extends Request {

    /**
     *
     */
    private static final long serialVersionUID = 9104443031942260805L;

    private String eph_pk;

    private String algo;

    private String key_type;

    private String use_mode;

    private String shared_info;

}
