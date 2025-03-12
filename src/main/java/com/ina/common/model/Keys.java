package com.ina.common.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class Keys {
    private String kid;
    private String kty;
    private String alg;
    private String use;
    private String crv;
    private String x;
    private String y;
}
