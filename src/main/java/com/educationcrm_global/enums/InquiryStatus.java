package com.educationcrm_global.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum InquiryStatus {
    INTERESTED_FOLLOW_UP("Interested - (follow up)"),
    INTERESTED_CLOSED("Interested - (closed)"),
    NOT_INTERESTED_CLOSED("Not Interested - (closed)"),
    PURCHASED_CLOSED("Purchased - (closed)"),
    OTHERS_CLOSED("Others - (closed)");

    private final String value;

    InquiryStatus(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    // Accept original UI/database values and enum constant names.
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static InquiryStatus fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (InquiryStatus item : values()) {
            if (item.value.equals(value) || item.name().equals(value)) {
                return item;
            }
        }
        throw new IllegalArgumentException("Unknown InquiryStatus: " + value);
    }
}
