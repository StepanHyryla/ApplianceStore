package com.epam.rd.autocode.assessment.appliances.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class LoggingServices {

    @Pointcut("within(com.epam.rd.autocode.assessment.appliances.service..*)")
    public void inServiceLayer() {}

    @Pointcut("within(com.epam.rd.autocode.assessment.appliances.controller..*)")
    public void inControllerLayer() {}

    @Around("inServiceLayer() || inControllerLayer()")
    public Object logExecutionDetails(ProceedingJoinPoint joinPoint) throws  Throwable {

        Class<?> targetClass = joinPoint.getTarget().getClass();
        Logger logger = LoggerFactory.getLogger(targetClass);

        String className = targetClass.getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        logger.info("--> [{}.{}] Call with arguments: {}",
                className,
                methodName,
                Arrays.toString(args));

        long start = System.currentTimeMillis();
        Object result = joinPoint.proceed();
        long executionTime = System.currentTimeMillis() - start;

        logger.info("<-- [{}.{}] Completed in {} ms. Result: {}",
                className,
                methodName,
                executionTime,
                result);

        return result;
    }

    @AfterThrowing(pointcut = "inServiceLayer() || inControllerLayer()", throwing = "ex")
    public void logError(JoinPoint joinPoint, Throwable ex) {
        Class<?> targetClass = joinPoint.getTarget().getClass();
        Logger logger = LoggerFactory.getLogger(targetClass);

        String className = targetClass.getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        logger.error("[{}.{}] FAILED! Error: {}",
                className,
                methodName,
                ex.getMessage());
    }
}
