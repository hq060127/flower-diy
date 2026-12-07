package com.example.bouquet.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 后台权限拦截：仅管理员可访问 /admin/**。
 */
@Component
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        Object role = session == null ? null : session.getAttribute("role");
        if ("ADMIN".equals(role)) {
            return true;
        }
        response.sendRedirect(request.getContextPath() + "/?denied=1");
        return false;
    }
}
