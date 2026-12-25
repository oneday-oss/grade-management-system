package com.jxust.grade.interceptor;

import com.jxust.grade.annotation.RepeatSubmit;
import com.jxust.grade.common.BizException;
import com.jxust.grade.security.LoginUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.concurrent.TimeUnit;

/**
 * 防重复提交拦截器：基于 Redis SETNX 实现
 */
@Component
@RequiredArgsConstructor
public class RepeatSubmitInterceptor implements HandlerInterceptor {

    private final StringRedisTemplate redisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        RepeatSubmit annotation = handlerMethod.getMethodAnnotation(RepeatSubmit.class);
        if (annotation == null || !"POST".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser user)) {
            return true;
        }
        String key = "repeat:" + user.getUserId() + ":" + request.getRequestURI();
        Boolean success = redisTemplate.opsForValue()
                .setIfAbsent(key, "1", annotation.interval(), TimeUnit.MILLISECONDS);
        if (!Boolean.TRUE.equals(success)) {
            throw new BizException("操作过于频繁，请勿重复提交");
        }
        return true;
    }
}
