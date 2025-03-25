package com.ina.common.crypto.model.keys;

import com.ina.common.model.Request;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class InjectBDKRequest extends Request {

    /**
     *
     */
    private static final long serialVersionUID = 9104443031942260805L;

    private String issuer;

    private String issuerId;

    private String keyAlias;

    private String key;

    private String kcv;

}
