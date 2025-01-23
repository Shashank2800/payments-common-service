package com.ina.common.health.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;

import com.ina.common.constants.ApiEndpoints;

@Controller
public class InaPayErrorController implements org.springframework.boot.web.servlet.error.ErrorController {

    @PostMapping(ApiEndpoints.ERROR)
    public String handleError() {
        return "error-proxy";
    }

    @PostMapping(ApiEndpoints.ERROR_PROXY)
    public String handleErrorProxyPage() {
        return ApiEndpoints.API + ApiEndpoints.V1_ERROR;
    }
}
