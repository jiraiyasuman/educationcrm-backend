package com.educationcrm_global.converter;


import com.educationcrm_global.enums.CallType;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class CallTypeConverter implements AttributeConverter<CallType, String> {

    @Override
    public String convertToDatabaseColumn(CallType value) {
        return value == null ? null : value.getValue();
    }

    @Override
    public CallType convertToEntityAttribute(String value) {
        return CallType.fromValue(value);
    }
}
