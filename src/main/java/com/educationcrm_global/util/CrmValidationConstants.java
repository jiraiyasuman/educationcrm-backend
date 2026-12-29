package com.educationcrm_global.util;

public final class CrmValidationConstants {
    private CrmValidationConstants() {}
    public static final int TEXT_MAX = 255;
    public static final int ORDER_ID_MAX = 255;
    public static final String ORDER_ID_REGEX = "[A-Za-z0-9][A-Za-z0-9_-]*";
    public static final String TEXT_INVALID = "Only English letters and spaces are allowed";
    public static final String ORDER_ID_INVALID = "Order ID must contain letters, digits, underscores or hyphens only";
    public static final int PAGE_MAX = 10_000;
    public static final int PAGE_SIZE_MAX = 100;
    public static final long IMAGE_MAX_BYTES = 5L * 1024 * 1024;
    public static final int MONEY_PRECISION = 19;
    public static final int MONEY_SCALE = 2;
}
