package com.ina.common.crypto.model.keys;

import com.ina.common.model.CommonResponse;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class IPEKKeyResponse extends CommonResponse {
    private IPEKGenerationResponse ipekGenerationResponse;

}
