package com.educationcrm_global.converter;

import com.educationcrm_global.enums.FeedbackReadStatus;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class FeedbackReadStatusConverter
        implements AttributeConverter<FeedbackReadStatus, String> {

    @Override
    public String convertToDatabaseColumn(
            FeedbackReadStatus status) {

        return status == null
                ? null
                : status.getValue();
    }

    @Override
    public FeedbackReadStatus convertToEntityAttribute(
            String value) {

        return value == null
                ? null
                : FeedbackReadStatus.fromValue(value);
    }
}