package com.example.bouquet.controller;

import com.example.bouquet.entity.User;
import com.example.bouquet.service.CartService;
import com.example.bouquet.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpServletResponse;

/**
 * 所有页面共享的登录信息、购物车数量，以及业务异常统一处理。
 */
@ControllerAdvice
public class GlobalControllerAdvice {

    private final UserService userService;
    private final CartService cartService;

    public GlobalControllerAdvice(UserService userService, CartService cartService) {
        this.userService = userService;
        this.cartService = cartService;
    }

    @ModelAttribute
    public void addCommon(HttpSession session, Model model) {
        Object userId = session.getAttribute("userId");
        if (userId instanceof Long id) {
            User user = userService.findById(id).orElse(null);
            if (user != null) {
                model.addAttribute("loginUser", user);
                model.addAttribute("cartCount", cartService.count(id));
            }
        }
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleBusinessError(IllegalArgumentException e, Model model, HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        model.addAttribute("message", e.getMessage());
        return "error";
    }
}
