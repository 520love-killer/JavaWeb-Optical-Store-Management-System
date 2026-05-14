package com.example.optical.config;

import com.example.optical.entity.Employee;
import com.example.optical.utils.RedisUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class LoginInterceptor implements HandlerInterceptor {

    private final RedisUtil redisUtil;

    @Value("${optical.login.token-name:OPTICAL_TOKEN}")
    private String tokenName;

    @Value("${optical.login.expire-seconds:7200}")
    private long loginExpireSeconds;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = getCookieValue(request, tokenName);
        if (token == null || token.isBlank()) {
            response.sendRedirect("/login");
            return false;
        }

        Object user = redisUtil.get("login:token:" + token);
        if (!(user instanceof Employee employee)) {
            response.sendRedirect("/login");
            return false;
        }

        // 每次访问续期，课程设计里可以清楚展示 Redis 登录 Session 的作用。
        redisUtil.expire("login:token:" + token, loginExpireSeconds);
        request.setAttribute("currentUser", employee);
        return true;
    }

    private String getCookieValue(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (name.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
