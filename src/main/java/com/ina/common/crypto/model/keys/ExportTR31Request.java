package com.ina.common.crypto.model.keys;

import com.ina.common.model.Request;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class ExportTR31Request extends Request {

    /**
     *
     */
    private static final long serialVersionUID = 9104443031942260805L;

    private String key_lmk;

    private String zmk_lmk;

}
