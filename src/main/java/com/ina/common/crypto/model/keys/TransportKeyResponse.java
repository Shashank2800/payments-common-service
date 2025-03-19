package com.ina.common.crypto.model.keys;

import com.ina.common.model.CommonResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransportKeyResponse extends CommonResponse {
    private TransportKeyInfo transportKeyInfo;

}
