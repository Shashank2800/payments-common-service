package com.ina.common.response.message;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;

import lombok.Data;

@Data
@Configuration
@PropertySource("classpath:messages.properties")
public class InaPayMessages {

    private Environment environment;

    public InaPayMessages(Environment environment) {
        this.environment = environment;
    }

    public String get(String propertyName) {
        return this.environment.getProperty(propertyName);
    }

    public String get(String propertyName, String defaultValue) {
        return this.environment.getProperty(propertyName, defaultValue);
    }

}
