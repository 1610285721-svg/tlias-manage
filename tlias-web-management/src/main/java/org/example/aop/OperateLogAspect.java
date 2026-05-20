package org.example.aop;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.example.mapper.EmpLogMapper;
import org.example.pojo.EmpLog;
import org.example.utils.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Aspect
@Component
public class OperateLogAspect {

    @Autowired
    private EmpLogMapper empLogMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Pointcut("@annotation(org.springframework.web.bind.annotation.PostMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.PutMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.DeleteMapping)")
    public void crudPointcut() {}

    @Around("crudPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long beginTime = System.currentTimeMillis();

        Object result = joinPoint.proceed();

        long endTime = System.currentTimeMillis();
        long costTime = endTime - beginTime;

        try {
            EmpLog empLog = new EmpLog();
            empLog.setOperateEmpId(UserContext.getUserId());
            empLog.setOperateEmpName(UserContext.getUserName());
            empLog.setOperateTime(LocalDateTime.now());
            empLog.setClassName(joinPoint.getTarget().getClass().getName());
            empLog.setMethodName(joinPoint.getSignature().getName());
            empLog.setMethodParams(objectMapper.writeValueAsString(joinPoint.getArgs()));
            empLog.setReturnValue(objectMapper.writeValueAsString(result));
            empLog.setCostTime(costTime);

            empLogMapper.insert(empLog);
        } catch (Exception e) {
            log.error("AOP记录操作日志失败", e);
        }

        return result;
    }
}
