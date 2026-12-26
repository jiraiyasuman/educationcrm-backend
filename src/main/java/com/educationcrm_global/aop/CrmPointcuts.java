package com.educationcrm_global.aop;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

/** Shared, deliberately narrow Spring AOP expressions. */
@Aspect
public class CrmPointcuts {
    @Pointcut("execution(public * com.educationcrm_global.controller..*.*(..))")
    public void controllers() {}

    @Pointcut("execution(public * com.educationcrm_global.service.impl.*ServiceImpl.*(..))"
        + " || execution(public * com.educationcrm_global.service.AuthService.*(..))"
        + " || execution(public * com.educationcrm_global.service.GmailApiService.*(..))")
    public void services() {}

    @Pointcut("controllers() && ("
        + "@annotation(org.springframework.web.bind.annotation.PostMapping)"
        + " || @annotation(org.springframework.web.bind.annotation.PutMapping)"
        + " || @annotation(org.springframework.web.bind.annotation.PatchMapping)"
        + " || @annotation(org.springframework.web.bind.annotation.DeleteMapping))")
    public void mutationEndpoints() {}
}
