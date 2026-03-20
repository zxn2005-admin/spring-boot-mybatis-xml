package com.neo.aspect;

import com.neo.annotation.OperationLog;
import com.neo.service.OperationLogService;
import com.neo.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final OperationLogService operationLogService;
    private final JwtUtil jwtUtil;

    @Pointcut("@annotation(com.neo.annotation.OperationLog)")
    public void operationLogPointCut() {
    }

    @Around("operationLogPointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long beginTime = System.currentTimeMillis();

        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        OperationLog operationLogAnnotation = method.getAnnotation(OperationLog.class);

        com.neo.model.OperationLog operationLog = new com.neo.model.OperationLog();
        operationLog.setOperation(operationLogAnnotation.value());
        operationLog.setMethod(point.getTarget().getClass().getName() + "." + method.getName());

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            operationLog.setIp(getIpAddress(request));

            String token = getJwtFromRequest(request);
            if (token != null) {
                try {
                    Long userId = jwtUtil.getUserIdFromToken(token);
                    String username = jwtUtil.getUsernameFromToken(token);
                    operationLog.setUserId(userId);
                    operationLog.setUsername(username);
                } catch (Exception e) {
                    log.warn("无法从Token获取用户信息");
                }
            }
        }

        if (operationLogAnnotation.saveParams()) {
            operationLog.setParams(getParams(point.getArgs()));
        }

        Object result;
        try {
            result = point.proceed();
            operationLog.setStatus(1);
        } catch (Exception e) {
            operationLog.setStatus(0);
            operationLog.setErrorMsg(e.getMessage());
            throw e;
        } finally {
            long endTime = System.currentTimeMillis();
            operationLog.setDuration((int) (endTime - beginTime));

            // 异步保存操作日志
            operationLogService.saveLogAsync(operationLog);
        }

        return result;
    }

    private String getParams(Object[] params) {
        if (params == null || params.length == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Object param : params) {
            if (param != null) {
                try {
                    String paramStr = param.toString();
                    // 密码脱敏处理
                    paramStr = maskSensitiveData(paramStr);
                    if (paramStr.length() > 500) {
                        paramStr = paramStr.substring(0, 500) + "...";
                    }
                    sb.append(paramStr).append("; ");
                } catch (Exception e) {
                    sb.append("[无法序列化参数]; ");
                }
            }
        }
        return sb.toString();
    }

    private String maskSensitiveData(String paramStr) {
        if (paramStr == null) {
            return null;
        }
        // 密码字段脱敏
        paramStr = paramStr.replaceAll("(passWord|password|pwd|passwd)([=:])([^,;}&\\]]*)", "$1$2******");
        // 手机号脱敏
        paramStr = paramStr.replaceAll("(1[3-9]\\d)\\d{4}(\\d{4})", "$1****$2");
        // 身份证号脱敏
        paramStr = paramStr.replaceAll("(\\d{6})\\d{8}(\\d{4})", "$1********$2");
        return paramStr;
    }

    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
