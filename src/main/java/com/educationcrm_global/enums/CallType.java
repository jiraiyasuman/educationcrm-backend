package com.educationcrm_global.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum CallType {
    INBOUND("Inbound Call"),
    OUTBOUND("Outbound Call");

    private final String value;

    CallType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    // Accept original UI/database values and enum constant names.
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static CallType fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (CallType item : values()) {
            if (item.value.equals(value) || item.name().equals(value)) {
                return item;
            }
        }
        throw new IllegalArgumentException("Unknown CallType: " + value);
    }
}
