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
public class TransportKeyRequest implements Serializable {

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
