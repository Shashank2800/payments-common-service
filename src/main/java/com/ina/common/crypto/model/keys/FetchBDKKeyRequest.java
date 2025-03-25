package com.ina.common.crypto.model.keys;

import com.ina.common.model.Request;
import lombok.*;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class FetchBDKKeyRequest extends Request {

    /**
     *
     */
    private static final long serialVersionUID = 9104443031942260805L;

    private String keyAlias;

}
