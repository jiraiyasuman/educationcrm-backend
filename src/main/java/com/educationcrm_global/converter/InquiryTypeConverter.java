package com.educationcrm_global.converter;


import com.educationcrm_global.enums.InquiryType;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class InquiryTypeConverter implements AttributeConverter<InquiryType, String> {

    @Override
    public String convertToDatabaseColumn(InquiryType value) {
        return value == null ? null : value.getValue();
    }

    @Override
    public InquiryType convertToEntityAttribute(String value) {
        return InquiryType.fromValue(value);
    }
}
