package com.ina.common.model;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import com.ina.common.enums.NextCommandDetails;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@JsonInclude(Include.NON_NULL)
public class ApiOutContext implements Serializable {

    /**
     *
     */
    private static final long serialVersionUID = 5195756328039560826L;

    private String timeStamp;
    private String outputRefId;
    private String code;
    private String status;
    private String message;
    private String addMessage;
    private NextCommandDetails nextCommandDetails;

}
