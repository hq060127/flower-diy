package com.example.bouquet.controller;

import com.example.bouquet.config.SessionUtils;
import com.example.bouquet.entity.CartItem;
import com.example.bouquet.service.CartService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/cart")
    public String cart(HttpSession session, Model model) {
        Long userId = SessionUtils.userId(session);
        List<CartItem> items = cartService.list(userId);
        model.addAttribute("items", items);
        model.addAttribute("itemsTotal", cartService.total(items));
        model.addAttribute("itemsQuantity", cartService.totalQuantity(items));
        return "cart";
    }

    @PostMapping("/cart/add")
    public String add(@RequestParam Long bouquetId, HttpSession session, RedirectAttributes ra) {
        Long userId = SessionUtils.userId(session);
        try {
            cartService.add(userId, bouquetId);
            ra.addFlashAttribute("msg", "已加入购物车");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/cart/update")
    public String update(@RequestParam Long itemId, @RequestParam int quantity,
                         HttpSession session, RedirectAttributes ra) {
        Long userId = SessionUtils.userId(session);
        try {
            cartService.updateQuantity(userId, itemId, quantity);
            ra.addFlashAttribute("msg", "数量已更新");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove")
    public String remove(@RequestParam Long itemId, HttpSession session, RedirectAttributes ra) {
        Long userId = SessionUtils.userId(session);
        cartService.remove(userId, itemId);
        ra.addFlashAttribute("msg", "已从购物车移除");
        return "redirect:/cart";
    }
}
