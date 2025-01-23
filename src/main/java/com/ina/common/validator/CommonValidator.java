package com.ina.common.validator;

import com.ina.common.model.CommonRequest;
import org.springframework.stereotype.Component;

import com.ina.common.exception.CommonValidationException;
import com.ina.common.model.ApiInContext;
import com.ina.common.model.DeviceMetadata;
import com.ina.common.response.message.InaPayMessages;

@Component
public abstract class CommonValidator<T> {

    public final InaPayMessages messages;

    protected CommonValidator(InaPayMessages messages) {
    	this.messages = messages;
    }

    public abstract void evaluate(T t) throws CommonValidationException;

    public void evaluateRequest(CommonRequest commonRequest) throws CommonValidationException {
        evaluate(commonRequest.getApiInContext());
        evaluate(commonRequest.getDeviceMetadata());
    }

    public void evaluate(ApiInContext apiInContext) throws CommonValidationException {

    }

    public void evaluate(DeviceMetadata deviceMetadata) throws CommonValidationException {

    }
}
