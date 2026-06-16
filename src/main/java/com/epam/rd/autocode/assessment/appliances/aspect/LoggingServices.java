package com.epam.rd.autocode.assessment.appliances.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.codec.LoggingCodecSupport;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingServices {

    private static final Logger logger = LoggerFactory.getLogger(LoggingServices.class);

    @Before(
            "@annotation(com.epam.rd.autocode.assessment.appliances.aspect.Loggable)")
    public void logBefore(JoinPoint joinPoint) {

        logger.info("Method called: {}",
                joinPoint.getSignature().getName());
    }

    @AfterReturning(
            "@annotation(com.epam.rd.autocode.assessment.appliances.aspect.Loggable)")
    public void logAfter(JoinPoint joinPoint) {

        logger.info("Method finished: {}",
                joinPoint.getSignature().getName());
    }

    @AfterThrowing(pointcut =
            "@annotation(com.epam.rd.autocode.assessment.appliances.aspect.Loggable)",
            throwing = "ex")
    public void logError(JoinPoint joinPoint, Throwable ex) {

        logger.error("Method {} failed with error: {}",
                joinPoint.getSignature().getName(),
                ex.getMessage());
    }
}
