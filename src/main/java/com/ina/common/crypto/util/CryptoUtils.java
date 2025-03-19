package com.ina.common.crypto.util;

import com.ina.common.exception.CommonValidationException;
import com.ina.common.model.ApiOutContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;


@Component
@Slf4j
public class CryptoUtils {


    public static CommonValidationException certHandlerException(String inputRefId, String code, String message) {
        return new CommonValidationException(
                inputRefId,
                code,
                message,
                null
        );
    }

    public static ApiOutContext getApiOutContext(String inputRefId, String code, String inaPayMessages) {
        ApiOutContext apiOutContext = new ApiOutContext();
        apiOutContext.setOutputRefId(inputRefId);
        apiOutContext.setCode(code);
        apiOutContext.setMessage(inaPayMessages);
        apiOutContext.setTimeStamp(String.valueOf(LocalDateTime.now(ZoneId.systemDefault())));
        return apiOutContext;
    }

    public static ApiOutContext getApiOutContext(String inputRefId, String code, String inaPayMessages, String status) {
        ApiOutContext apiOutContext = new ApiOutContext();
        apiOutContext.setOutputRefId(inputRefId);
        apiOutContext.setCode(code);
        apiOutContext.setMessage(inaPayMessages);
        apiOutContext.setTimeStamp(String.valueOf(LocalDateTime.now(ZoneId.systemDefault())));
        apiOutContext.setStatus(status);
        return apiOutContext;
    }


}
