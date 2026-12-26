package com.educationcrm_global.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum FeedbackReadStatus {

    READ("read"),
    UNREAD("unread");

    private final String value;

    FeedbackReadStatus(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static FeedbackReadStatus fromValue(String value) {

        if (value == null) {
            return null;
        }

        for (FeedbackReadStatus status : values()) {

            if (status.value.equalsIgnoreCase(value)
                    || status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }

        throw new IllegalArgumentException(
            "Invalid feedback read status: " + value
        );
    }
}