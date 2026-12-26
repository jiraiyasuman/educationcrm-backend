package com.educationcrm_global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.educationcrm_global.enums.CallType;
import com.educationcrm_global.enums.FeedbackReadStatus;
import com.educationcrm_global.enums.InquiryStatus;
import com.educationcrm_global.enums.InquiryType;

@Configuration
public class EnumBindingConfig implements WebMvcConfigurer {

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(String.class, InquiryType.class, InquiryType::fromValue);
        registry.addConverter(String.class, CallType.class, CallType::fromValue);
        registry.addConverter(String.class, InquiryStatus.class, InquiryStatus::fromValue);
        registry.addConverter(String.class, FeedbackReadStatus.class, FeedbackReadStatus::fromValue);
    }
}
