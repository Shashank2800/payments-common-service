package com.ina.common.crypto.model.keys;

import com.ina.common.model.CommonResponse;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class TransportKeyResponse extends CommonResponse {
    private TransportKeyInfo transportKeyInfo;

}
