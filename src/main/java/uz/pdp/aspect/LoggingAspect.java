package uz.pdp.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class LoggingAspect {

    /** service paketidagi hamma klasslarning hamma public metodlari */
    @Pointcut("execution(public * uz.pdp.service.*.*(..))")
    public void serviceMethods() {
    }

    @Before("serviceMethods()")
    public void before(JoinPoint jp) {
        System.out.println("[AOP before] " + jp.getSignature().toShortString()
                + " args=" + Arrays.toString(jp.getArgs()));
    }

    @AfterReturning(pointcut = "serviceMethods()", returning = "result")
    public void afterReturning(JoinPoint jp, Object result) {
        System.out.println("[AOP return] " + jp.getSignature().toShortString() + " -> " + result);
    }

    @AfterThrowing(pointcut = "serviceMethods()", throwing = "e")
    public void afterThrowing(JoinPoint jp, Exception e) {
        System.out.println("[AOP throw]  " + jp.getSignature().toShortString() + " -> " + e);
    }

    /** @Timed qo'yilgan metodlar */
    @Around("@annotation(uz.pdp.aspect.Timed)")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.nanoTime();
        try {
            return pjp.proceed();
        } finally {
            System.out.println("[AOP around] " + pjp.getSignature().toShortString()
                    + " " + (System.nanoTime() - start) / 1_000_000 + " ms");
        }
    }
}
