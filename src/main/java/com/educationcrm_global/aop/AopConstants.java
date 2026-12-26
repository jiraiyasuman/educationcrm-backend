package com.educationcrm_global.aop;

import org.springframework.core.Ordered;

public final class AopConstants {
    private AopConstants() {}

    public static final String REQUEST_ID = "requestId";
    public static final String REQUEST_ID_HEADER = "X-Request-ID";
    public static final String SERVICE_METRIC = "crm.service.duration";
    public static final String SECURITY_AUDIT_LOGGER = "educationcrm.audit";
    public static final String ACCESS_LOGGER = "educationcrm.access";

    // Wrap authorization and transaction advice. Do not rely on self-invocation.
    public static final int AUDIT_ORDER = Ordered.HIGHEST_PRECEDENCE + 100;
    public static final int CONTROLLER_ORDER = Ordered.HIGHEST_PRECEDENCE + 110;
    public static final int SERVICE_ORDER = Ordered.HIGHEST_PRECEDENCE + 120;
    public static final int REQUEST_FILTER_ORDER = Ordered.HIGHEST_PRECEDENCE + 20;
}
