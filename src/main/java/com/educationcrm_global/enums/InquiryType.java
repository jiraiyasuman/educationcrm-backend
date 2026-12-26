package com.educationcrm_global.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum InquiryType {
    CALL("Call"),
    MAIL("Mail"),
    WEBSITE("Website"),
    SOCIAL_NETWORK("Social Network"),
    FRIEND_REFERENCE("Friend Reference"),
    ADVERTISEMENT("Advertisement"),
    OTHER("Other");

    private final String value;

    InquiryType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    // Accept original UI/database values and enum constant names.
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static InquiryType fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (InquiryType item : values()) {
            if (item.value.equals(value) || item.name().equals(value)) {
                return item;
            }
        }
        throw new IllegalArgumentException("Unknown InquiryType: " + value);
    }
}
