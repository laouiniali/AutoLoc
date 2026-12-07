package tn.esprit.autoloc.Config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    @Before("execution(* tn.esprit.autoloc.service..*(..))")
    public void logBefore(JoinPoint joinPoint) {
        log.info(">>> DEBUT : {} | Parametres : {}",
                joinPoint.getSignature().getName(),
                Arrays.deepToString(joinPoint.getArgs()));
    }

    @After("execution(* tn.esprit.autoloc.service..*(..))")
    public void logAfter(JoinPoint joinPoint) {
        log.info("<<< FIN : {}", joinPoint.getSignature().getName());
    }
}
