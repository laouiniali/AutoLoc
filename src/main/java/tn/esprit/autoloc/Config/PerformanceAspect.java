package tn.esprit.autoloc.Config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class PerformanceAspect {

    @Around("execution(* tn.esprit.autoloc.service..*(..))")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long durationMs = (System.nanoTime() - start) / 1_000_000;
            String methodName = joinPoint.getSignature().getName();
            log.info("[PERFORMANCE] {} : {} ms", methodName, durationMs);

            if (durationMs > 1000) {
                log.warn("[PERFORMANCE LENTE] {} a depasse 1000 ms ({} ms)",
                        methodName, durationMs);
            }
        }
    }
}
