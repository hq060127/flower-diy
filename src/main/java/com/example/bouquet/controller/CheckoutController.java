package com.example.bouquet.controller;

import com.example.bouquet.config.SessionUtils;
import com.example.bouquet.entity.Bouquet;
import com.example.bouquet.entity.CartItem;
import com.example.bouquet.entity.Order;
import com.example.bouquet.entity.User;
import com.example.bouquet.service.BouquetService;
import com.example.bouquet.service.CartService;
import com.example.bouquet.service.OrderService;
import com.example.bouquet.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class CheckoutController {

    private final CartService cartService;
    private final BouquetService bouquetService;
    private final OrderService orderService;
    private final UserService userService;

    public CheckoutController(CartService cartService, BouquetService bouquetService,
                              OrderService orderService, UserService userService) {
        this.cartService = cartService;
        this.bouquetService = bouquetService;
        this.orderService = orderService;
        this.userService = userService;
    }

    @GetMapping("/checkout")
    public String checkout(@RequestParam(value = "bouquetId", required = false) Long bouquetId,
                           HttpSession session, Model model) {
        Long userId = SessionUtils.userId(session);
        User user = userService.getRequired(userId);
        if (bouquetId != null) {
            Bouquet bouquet = bouquetService.getOwned(bouquetId, userId);
            model.addAttribute("bouquet", bouquet);
            model.addAttribute("items", List.of());
            model.addAttribute("total", bouquet.getTotalPrice());
        } else {
            List<CartItem> items = cartService.list(userId);
            if (items.isEmpty()) {
                return "redirect:/cart";
            }
            model.addAttribute("items", items);
            model.addAttribute("bouquet", null);
            model.addAttribute("total", cartService.total(items));
        }
        model.addAttribute("me", user);
        model.addAttribute("bouquetId", bouquetId);
        return "checkout";
    }

    @PostMapping("/checkout")
    public String submit(@RequestParam(value = "bouquetId", required = false) Long bouquetId,
                         @RequestParam String receiver,
                         @RequestParam String phone,
                         @RequestParam String address,
                         @RequestParam(required = false) String note,
                         HttpSession session, RedirectAttributes ra) {
        Long userId = SessionUtils.userId(session);
        try {
            Order order = bouquetId != null
                    ? orderService.createFromBouquet(userId, bouquetId, receiver, phone, address, note, true)
                    : orderService.createFromCart(userId, receiver, phone, address, note);
            ra.addFlashAttribute("msg", "下单成功！花束的样子已发送给商家");
            return "redirect:/orders/" + order.getId();
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return bouquetId != null
                    ? "redirect:/checkout?bouquetId=" + bouquetId
                    : "redirect:/checkout";
        }
    }
}
