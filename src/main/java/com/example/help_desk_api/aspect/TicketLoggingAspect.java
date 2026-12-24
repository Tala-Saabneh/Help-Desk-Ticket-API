
package com.example.help_desk_api.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class TicketLoggingAspect {

    private static final Logger logger =
            LoggerFactory.getLogger(TicketLoggingAspect.class);

    // Logs ticket service operations.
    @Around(
        "execution(* com.example.help_desk_api.service.TicketService.createTicket(..)) || " +
        "execution(* com.example.help_desk_api.service.TicketService.assignTicket(..)) || " +
        "execution(* com.example.help_desk_api.service.TicketService.claimTicket(..)) || " +
        "execution(* com.example.help_desk_api.service.TicketService.updateTicketStatus(..)) || " +
        "execution(* com.example.help_desk_api.service.TicketService.addComment(..))"
    )
    public Object logOperation(ProceedingJoinPoint joinPoint) throws Throwable {
logger.info("AOP INTERCEPTED: {}", joinPoint.getSignature().getName());
        String operation = joinPoint.getSignature().getName();
        Object[] arguments = joinPoint.getArgs();

        Long actorId = getActorId(operation, arguments);
        long startTime = System.currentTimeMillis();

        try {
            Object result = joinPoint.proceed();

            long duration = System.currentTimeMillis() - startTime;

            logger.info(
                    "Operation: {}, Actor ID: {}, Duration: {} ms, Status: SUCCESS",
                    operation, actorId, duration
            );

            return result;

        } catch (Throwable ex) {

            long duration = System.currentTimeMillis() - startTime;

            logger.error(
                    "Operation: {}, Actor ID: {}, Duration: {} ms, Exception: {}",
                    operation, actorId, duration,
                    ex.getClass().getSimpleName()
            );

            throw ex;
        }
    }

    private Long getActorId(String operation, Object[] arguments) {

        if (operation.equals("addComment")) {
            return (Long) arguments[1];
        }

        return (Long) arguments[arguments.length - 1];
    }
}
