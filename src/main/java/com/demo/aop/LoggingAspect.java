package com.demo.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Logging Aspect — demonstrates AOP concepts:
 * - @Aspect, @Component
 * - @Pointcut  (reusable pointcut expressions)
 * - @Before    (pre-method advice)
 * - @After     (post-method advice)
 * - @AfterReturning (on success)
 * - @AfterThrowing  (on exception)
 * - @Around    (wraps method — performance timing)
 */
@Aspect
@Component
@Slf4j
public class LoggingAspect {

    // ── Reusable Pointcuts ────────────────────────────────────────────
    @Pointcut("within(com.demo.service..*)")
    public void serviceLayer() {}

    @Pointcut("within(com.demo.controller..*)")
    public void controllerLayer() {}

    @Pointcut("@annotation(org.springframework.transaction.annotation.Transactional)")
    public void transactionalMethods() {}

    // ── @Before Advice ────────────────────────────────────────────────
    @Before("serviceLayer()")
    public void logBeforeService(JoinPoint jp) {
        log.debug("[AOP BEFORE] {}.{}() → args: {}",
                jp.getTarget().getClass().getSimpleName(),
                jp.getSignature().getName(),
                Arrays.toString(jp.getArgs()));
    }

    // ── @AfterReturning Advice ────────────────────────────────────────
    @AfterReturning(pointcut = "serviceLayer()", returning = "result")
    public void logAfterReturning(JoinPoint jp, Object result) {
        log.debug("[AOP RETURN] {}.{}() → returned: {}",
                jp.getTarget().getClass().getSimpleName(),
                jp.getSignature().getName(),
                result);
    }

    // ── @AfterThrowing Advice ─────────────────────────────────────────
    @AfterThrowing(pointcut = "serviceLayer()", throwing = "ex")
    public void logAfterThrowing(JoinPoint jp, Throwable ex) {
        log.error("[AOP EXCEPTION] {}.{}() threw: {}",
                jp.getTarget().getClass().getSimpleName(),
                jp.getSignature().getName(),
                ex.getMessage());
    }

    // ── @Around Advice (Performance Timer) ───────────────────────────
    @Around("controllerLayer()")
    public Object measureExecutionTime(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            Object result = pjp.proceed();
            long elapsed = System.currentTimeMillis() - start;
            log.info("[AOP PERF] {}.{}() completed in {} ms",
                    pjp.getTarget().getClass().getSimpleName(),
                    pjp.getSignature().getName(),
                    elapsed);
            return result;
        } catch (Throwable t) {
            log.error("[AOP PERF] {}.{}() failed after {} ms",
                    pjp.getTarget().getClass().getSimpleName(),
                    pjp.getSignature().getName(),
                    System.currentTimeMillis() - start);
            throw t;
        }
    }

    // ── @Around on @Transactional ─────────────────────────────────────
    @Around("transactionalMethods()")
    public Object logTransactions(ProceedingJoinPoint pjp) throws Throwable {
        log.debug("[AOP TX] BEGIN → {}.{}()",
                pjp.getTarget().getClass().getSimpleName(),
                pjp.getSignature().getName());
        try {
            Object result = pjp.proceed();
            log.debug("[AOP TX] COMMIT → {}.{}()",
                    pjp.getTarget().getClass().getSimpleName(),
                    pjp.getSignature().getName());
            return result;
        } catch (Throwable t) {
            log.error("[AOP TX] ROLLBACK → {}.{}() due to: {}",
                    pjp.getTarget().getClass().getSimpleName(),
                    pjp.getSignature().getName(),
                    t.getMessage());
            throw t;
        }
    }
}
