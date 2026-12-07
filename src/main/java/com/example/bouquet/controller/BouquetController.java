package com.example.bouquet.controller;

import com.example.bouquet.config.SessionUtils;
import com.example.bouquet.entity.Bouquet;
import com.example.bouquet.entity.Wrapping;
import com.example.bouquet.service.BouquetItemForm;
import com.example.bouquet.service.BouquetService;
import com.example.bouquet.service.CardCatalog;
import com.example.bouquet.service.CartService;
import com.example.bouquet.service.FlowerService;
import com.example.bouquet.service.WrappingService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
public class BouquetController {

    private final FlowerService flowerService;
    private final WrappingService wrappingService;
    private final BouquetService bouquetService;
    private final CartService cartService;
    private final CardCatalog cardCatalog;

    public BouquetController(FlowerService flowerService, WrappingService wrappingService,
                             BouquetService bouquetService, CartService cartService,
                             CardCatalog cardCatalog) {
        this.flowerService = flowerService;
        this.wrappingService = wrappingService;
        this.bouquetService = bouquetService;
        this.cartService = cartService;
        this.cardCatalog = cardCatalog;
    }

    /** 新的一束：从零开始搭配 */
    @GetMapping("/builder")
    public String builder(@RequestParam(value = "copy", required = false) Long copy,
                          HttpSession session, Model model) {
        Long userId = SessionUtils.userId(session);
        List<BouquetItemForm> forms = new ArrayList<>();
        String name = "";
        String remark = "";
        Long wrappingId = null;
        Long bouquetId = null;
        String cardCode = null;

        if (copy != null) {
            Bouquet source = bouquetService.getOwned(copy, userId);
            forms = bouquetService.toForms(source);
            name = source.getName() + " 新搭配";
            remark = source.getRemark();
            wrappingId = source.getWrapping() == null ? null : source.getWrapping().getId();
            cardCode = source.getCardCode();
        }

        String restoreItems = (String) model.getAttribute("restoreItems");
        if (restoreItems != null) {
            name = (String) model.getAttribute("restoreName");
            remark = (String) model.getAttribute("restoreRemark");
            Object restoreWrapping = model.getAttribute("restoreWrapping");
            wrappingId = restoreWrapping == null ? null : Long.valueOf(restoreWrapping.toString());
            Object restoreCard = model.getAttribute("restoreCard");
            cardCode = restoreCard == null ? null : restoreCard.toString();
        }

        model.addAttribute("flowers", flowerService.listActive());
        model.addAttribute("wrappings", wrappingService.listActive());
        model.addAttribute("cardStyles", cardCatalog.options());
        model.addAttribute("presetItems", restoreItems != null ? restoreItems : itemsSpec(forms));
        model.addAttribute("presetWrapping", wrappingId);
        model.addAttribute("presetCard", cardCode);
        model.addAttribute("presetName", name == null ? "" : name);
        model.addAttribute("presetRemark", remark == null ? "" : remark);
        model.addAttribute("bouquetId", bouquetId);
        model.addAttribute("editing", false);
        return "builder";
    }

    /** 继续编辑某一束草稿 */
    @GetMapping("/builder/{id}")
    public String edit(@PathVariable Long id, HttpSession session, Model model) {
        Long userId = SessionUtils.userId(session);
        Bouquet bouquet = bouquetService.getOwned(id, userId);
        model.addAttribute("flowers", flowerService.listActive());
        model.addAttribute("wrappings", wrappingService.listActive());
        model.addAttribute("cardStyles", cardCatalog.options());
        model.addAttribute("presetItems", itemsSpec(bouquetService.toForms(bouquet)));
        model.addAttribute("presetWrapping", bouquet.getWrapping() == null ? null : bouquet.getWrapping().getId());
        model.addAttribute("presetCard", bouquet.getCardCode());
        model.addAttribute("presetName", bouquet.getName());
        model.addAttribute("presetRemark", bouquet.getRemark());
        model.addAttribute("bouquetId", bouquet.getId());
        model.addAttribute("editing", true);
        return "builder";
    }

    /** 保存 / 加入购物车 / 发送给商家 */
    @PostMapping("/builder/save")
    public String save(@RequestParam(value = "id", required = false) Long id,
                       @RequestParam(value = "name", required = false) String name,
                       @RequestParam(value = "remark", required = false) String remark,
                       @RequestParam(value = "wrappingId", required = false) Long wrappingId,
                       @RequestParam(value = "card", required = false) String cardCode,
                       @RequestParam(value = "items", defaultValue = "") String items,
                       @RequestParam(value = "action", defaultValue = "save") String action,
                       HttpSession session, RedirectAttributes ra) {
        Long userId = SessionUtils.userId(session);
        try {
            if (wrappingId == null) {
                throw new IllegalArgumentException("请先为花束挑选一个包装袋");
            }
            Wrapping wrapping = wrappingService.getActive(wrappingId);
            Bouquet bouquet = bouquetService.save(userId, id, name, remark, wrappingId, wrapping,
                    cardCatalog.find(cardCode), parseItems(items));

            switch (action) {
                case "cart" -> {
                    cartService.add(userId, bouquet.getId());
                    ra.addFlashAttribute("msg", "花束已加入购物车，可继续搭配或直接结算");
                    return "redirect:/cart";
                }
                case "checkout" -> {
                    return "redirect:/checkout?bouquetId=" + bouquet.getId();
                }
                default -> {
                    ra.addFlashAttribute("msg", "保存成功！成品花束已存进【我的花束】");
                    return "redirect:/bouquets/" + bouquet.getId();
                }
            }
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            ra.addFlashAttribute("restoreItems", items);
            ra.addFlashAttribute("restoreName", name);
            ra.addFlashAttribute("restoreRemark", remark);
            ra.addFlashAttribute("restoreWrapping", wrappingId);
            ra.addFlashAttribute("restoreCard", cardCode);
            return id == null ? "redirect:/builder" : "redirect:/builder/" + id;
        }
    }

    @GetMapping("/bouquets")
    public String mine(HttpSession session, Model model) {
        Long userId = SessionUtils.userId(session);
        List<Bouquet> bouquets = bouquetService.listMine(userId);
        model.addAttribute("bouquets", bouquets);
        model.addAttribute("totalStems", bouquets.stream().mapToInt(Bouquet::getTotalStems).sum());
        model.addAttribute("spent", bouquets.stream()
                .filter(b -> Bouquet.STATUS_ORDERED.equals(b.getStatus()))
                .map(Bouquet::getTotalPrice)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add));
        return "bouquets";
    }

    @GetMapping("/bouquets/{id}")
    public String detail(@PathVariable Long id, HttpSession session, Model model) {
        Long userId = SessionUtils.userId(session);
        Bouquet bouquet = bouquetService.getOwned(id, userId);
        model.addAttribute("bouquet", bouquet);
        return "bouquet-detail";
    }

    @PostMapping("/bouquets/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        Long userId = SessionUtils.userId(session);
        try {
            bouquetService.delete(id, userId);
            ra.addFlashAttribute("msg", "花束已删除");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/bouquets";
    }

    @PostMapping("/bouquets/{id}/cart")
    public String addToCart(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        Long userId = SessionUtils.userId(session);
        try {
            cartService.add(userId, id);
            ra.addFlashAttribute("msg", "已加入购物车");
            return "redirect:/cart";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/bouquets/" + id;
        }
    }

    /** "id:qty,id:qty" 形式的提交串 */
    private List<BouquetItemForm> parseItems(String items) {
        List<BouquetItemForm> forms = new ArrayList<>();
        if (items == null || items.isBlank()) {
            return forms;
        }
        for (String part : items.split(",")) {
            String[] pair = part.trim().split(":");
            if (pair.length != 2) {
                continue;
            }
            try {
                forms.add(new BouquetItemForm(Long.valueOf(pair[0].trim()), Integer.valueOf(pair[1].trim())));
            } catch (NumberFormatException ignored) {
                // 忽略非法片段
            }
        }
        if (forms.isEmpty()) {
            throw new IllegalArgumentException("请至少挑选一支花材");
        }
        return forms;
    }

    private String itemsSpec(List<BouquetItemForm> forms) {
        StringBuilder sb = new StringBuilder();
        for (BouquetItemForm form : forms) {
            if (sb.length() > 0) {
                sb.append(",");
            }
            sb.append(form.flowerId()).append(":").append(form.quantity());
        }
        return sb.toString();
    }
}
