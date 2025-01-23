package com.ina.common.health.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.ina.common.constants.AppErrorConstants;
import com.ina.common.dao.CommonEntityTestRepository;
import com.ina.common.dao.entity.CommonEntityTest;
import com.ina.common.exception.CommonValidationException;
import com.ina.common.model.ApiOutContext;
import com.ina.common.model.CommonRequest;
import com.ina.common.model.CommonResponse;
import com.ina.common.response.message.InaPayMessages;
import com.ina.common.validator.CommonValidator;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class HealthService extends CommonValidator<CommonRequest> {

    private CommonEntityTestRepository commonEntityTestRepository;
    
    private final InaPayMessages inaPayMessages;

    public HealthService(CommonEntityTestRepository configRepository, InaPayMessages inaPayMessages) {
    	super(inaPayMessages);
    	this.commonEntityTestRepository = configRepository;
    	this.inaPayMessages = inaPayMessages;
    }

    public CommonResponse health(CommonRequest request) {
        log.info("Inside health method");
        evaluate(request);
        Optional<CommonEntityTest> mhConfigOpt = commonEntityTestRepository.findById(1);
        if (mhConfigOpt.isPresent()) {
            log.info("DB is connected successfully...");
        } else {
            log.info("DB is NOT connected...");
        }
        return CommonResponse.builder().apiOutContext(ApiOutContext.builder()
                .outputRefId(request.getApiInContext().getInputRefId())
                .code(AppErrorConstants.SUCCESS_CODE)
                .addMessage(inaPayMessages.get(AppErrorConstants.SUCCESS_CODE))
                .build()).build();

    }

    @Override
    public void evaluate(CommonRequest t) throws CommonValidationException {
        evaluateRequest(t);
    }

}
