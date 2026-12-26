package com.educationcrm_global.converter;

import com.educationcrm_global.enums.InquiryStatus;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class InquiryStatusConverter implements AttributeConverter<InquiryStatus, String> {

    @Override
    public String convertToDatabaseColumn(InquiryStatus value) {
        return value == null ? null : value.getValue();
    }

    @Override
    public InquiryStatus convertToEntityAttribute(String value) {
        return InquiryStatus.fromValue(value);
    }
}
