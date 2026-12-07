package com.example.bouquet.config;

import jakarta.servlet.http.HttpSession;

/**
 * 会话中登录用户信息的读取工具。
 */
public final class SessionUtils {

    private SessionUtils() {
    }

    public static Long userId(HttpSession session) {
        Object value = session.getAttribute("userId");
        return value instanceof Long id ? id : null;
    }

    public static String username(HttpSession session) {
        Object value = session.getAttribute("username");
        return value == null ? null : value.toString();
    }

    public static boolean isAdmin(HttpSession session) {
        return "ADMIN".equals(session.getAttribute("role"));
    }
}
