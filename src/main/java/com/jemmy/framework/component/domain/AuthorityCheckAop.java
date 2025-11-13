package com.jemmy.framework.component.domain;

import com.jemmy.framework.exception.ResultException;
import com.jemmy.framework.utils.result.Result;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Aspect
@Order(1)
public class AuthorityCheckAop {

    private final DomainController domainController;

    public AuthorityCheckAop(DomainController domainController) {
        this.domainController = domainController;
    }

    @Pointcut("@annotation(com.jemmy.framework.component.domain.AuthorityCheck)")
    public void pointcut() {
    }

    @Before("pointcut()")
    public void before() {
        System.out.println("Before");
    }

    @Around("pointcut() && @annotation(act)")
    public Object around(ProceedingJoinPoint joinPoint, AuthorityCheck act) throws Throwable {
        if (!domainController.check(act.value())) {
            throw new ResultException(Result.HTTP403());
        }
        return joinPoint.proceed();
    }
}