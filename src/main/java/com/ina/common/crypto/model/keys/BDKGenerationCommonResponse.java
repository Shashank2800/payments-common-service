package com.ina.common.crypto.model.keys;

import com.ina.common.model.CommonResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BDKGenerationCommonResponse extends CommonResponse {

    /**
     *
     */
    private static final long serialVersionUID = 9104443031942260805L;

   private BDKGenerationResponse bdkGenerationResponse;


}
