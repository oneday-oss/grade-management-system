package com.jxust.grade.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jxust.grade.annotation.OperLog;
import com.jxust.grade.common.IpUtils;
import com.jxust.grade.entity.SysOperLog;
import com.jxust.grade.mapper.SysOperLogMapper;
import com.jxust.grade.security.LoginUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 操作日志切面：记录操作人、请求地址、参数、耗时与结果
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperLogAspect {

    private static final Pattern PASSWORD_PATTERN = Pattern.compile("(\"password\"\\s*:\\s*\")([^\"]*)(\")");
    private static final Pattern CAPTCHA_PATTERN = Pattern.compile("(\"captchaCode\"\\s*:\\s*\")([^\"]*)(\")");

    private final SysOperLogMapper operLogMapper;
    private final ObjectMapper objectMapper;

    @Around("@annotation(operLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperLog operLog) throws Throwable {
        long start = System.currentTimeMillis();
        SysOperLog record = new SysOperLog();
        record.setModule(operLog.module());
        record.setOperation(operLog.operation());
        record.setCreatedAt(LocalDateTime.now());

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser user) {
            record.setUserId(user.getUserId());
            record.setUsername(user.getUsername());
        }

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            record.setRequestUri(request.getRequestURI());
            record.setRequestMethod(request.getMethod());
            record.setIp(IpUtils.getIp(request));
        }
        record.setMethod(joinPoint.getSignature().getDeclaringTypeName() + "." + joinPoint.getSignature().getName());
        record.setParams(buildParams(joinPoint));

        try {
            Object result = joinPoint.proceed();
            record.setStatus(1);
            return result;
        } catch (Throwable e) {
            record.setStatus(0);
            String params = record.getParams() == null ? "" : record.getParams();
            record.setParams(truncate(params + " | 异常：" + e.getMessage()));
            throw e;
        } finally {
            record.setCostMs((int) (System.currentTimeMillis() - start));
            try {
                operLogMapper.insert(record);
            } catch (Exception ex) {
                log.warn("保存操作日志失败：{}", ex.getMessage());
            }
        }
    }

    private String buildParams(ProceedingJoinPoint joinPoint) {
        try {
            List<Object> args = new ArrayList<>();
            for (Object arg : joinPoint.getArgs()) {
                if (arg == null || arg instanceof HttpServletRequest || arg instanceof HttpServletResponse
                        || arg instanceof MultipartFile) {
                    continue;
                }
                args.add(arg);
            }
            if (args.isEmpty()) {
                return "{}";
            }
            String json = objectMapper.writeValueAsString(args);
            json = PASSWORD_PATTERN.matcher(json).replaceAll("$1******$3");
            json = CAPTCHA_PATTERN.matcher(json).replaceAll("$1******$3");
            return truncate(json);
        } catch (Exception e) {
            return "{}";
        }
    }

    private String truncate(String text) {
        if (text == null) {
            return null;
        }
        return text.length() > 950 ? text.substring(0, 950) + "..." : text;
    }
}
