package com.example.bouquet.controller;

import com.example.bouquet.config.SessionUtils;
import com.example.bouquet.entity.Order;
import com.example.bouquet.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/orders")
    public String list(HttpSession session, Model model) {
        Long userId = SessionUtils.userId(session);
        List<Order> orders = orderService.listMine(userId);
        model.addAttribute("orders", orders);
        return "orders";
    }

    @GetMapping("/orders/{id}")
    public String detail(@PathVariable Long id, HttpSession session, Model model) {
        Long userId = SessionUtils.userId(session);
        model.addAttribute("order", orderService.getOwned(id, userId));
        return "order-detail";
    }

    @PostMapping("/orders/{id}/cancel")
    public String cancel(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        Long userId = SessionUtils.userId(session);
        try {
            orderService.cancel(id, userId);
            ra.addFlashAttribute("msg", "订单已取消");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders/" + id;
    }
}
