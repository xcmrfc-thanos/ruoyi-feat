package com.ruoyi.framework.config;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import tech.smartboot.feat.cloud.annotation.Bean;

@Bean
public class ValidatorConfig {

    @Bean("validator")
    public Validator validator() {
        return Validation.buildDefaultValidatorFactory().getValidator();
    }
}
