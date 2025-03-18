package com.ina.common.health.controller;

import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ina.common.constants.ApiEndpoints;
import com.ina.common.constants.AppErrorConstants;
import com.ina.common.health.service.HealthService;
import com.ina.common.model.ApiOutContext;
import com.ina.common.model.CommonRequest;
import com.ina.common.model.CommonResponse;
import com.ina.common.response.message.InaPayMessages;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = ApiEndpoints.API, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
@Slf4j
public class InaPayHealthController {

    private final InaPayMessages messages;

    private final HealthService healthService;
    
    public InaPayHealthController(InaPayMessages messages, HealthService healthService) {
    	this.messages = messages;
    	this.healthService = healthService;
    }

    @PostMapping(ApiEndpoints.V1_HEALTH_PING)
    public CommonResponse ping(@RequestBody @Validated CommonRequest request) {
        log.info("Inside ping method");
        CommonResponse commonResponse = new CommonResponse();
        ApiOutContext apiOutContext = new ApiOutContext();
        apiOutContext.setOutputRefId(request.getApiInContext().getInputRefId());
        apiOutContext.setAddMessage("Success");
        apiOutContext.setCode("0000");
        commonResponse.setApiOutContext(apiOutContext);
        return commonResponse;

    }

    @PostMapping(ApiEndpoints.V1_HEALTH_CHECK)
    public CommonResponse health(@RequestBody @Validated CommonRequest request) {
        log.info("Inside health method");
        return healthService.health(request);
    }

    @PostMapping(ApiEndpoints.V1_ERROR)
    public CommonResponse handleErrorPage() {
        CommonResponse commonResponse = new CommonResponse();
        ApiOutContext apiOutContext = new ApiOutContext();
        apiOutContext.setAddMessage(messages.get(AppErrorConstants.ERROR_BAD_REQUEST));
        apiOutContext.setCode(AppErrorConstants.ERROR_BAD_REQUEST);
        commonResponse.setApiOutContext(apiOutContext);
        return commonResponse;
    }


}
