package com.example.bouquet.controller;

import com.example.bouquet.entity.Flower;
import com.example.bouquet.service.FlowerService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class FlowerController {

    private final FlowerService flowerService;

    public FlowerController(FlowerService flowerService) {
        this.flowerService = flowerService;
    }

    /** 花材图鉴：关键词、分类、价格区间条件查询 + 分页 */
    @GetMapping("/flowers")
    public String list(@RequestParam(value = "page", defaultValue = "1") int page,
                       @RequestParam(value = "keyword", required = false) String keyword,
                       @RequestParam(value = "category", required = false) String category,
                       @RequestParam(value = "minPrice", required = false) BigDecimal minPrice,
                       @RequestParam(value = "maxPrice", required = false) BigDecimal maxPrice,
                       Model model) {
        Page<Flower> flowers = flowerService.search(keyword, category, minPrice, maxPrice, page - 1, 8);
        if (flowers.getTotalPages() > 0 && page > flowers.getTotalPages()) {
            flowers = flowerService.search(keyword, category, minPrice, maxPrice, flowers.getTotalPages() - 1, 8);
        }
        model.addAttribute("flowers", flowers);
        model.addAttribute("categories", flowerService.categories());
        model.addAttribute("keyword", keyword);
        model.addAttribute("category", category);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        return "flowers";
    }

    @GetMapping("/flowers/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Flower flower = flowerService.getRequired(id);
        List<Flower> related = flowerService.listActive().stream()
                .filter(f -> !f.getId().equals(id))
                .limit(4)
                .toList();
        model.addAttribute("flower", flower);
        model.addAttribute("related", related);
        return "flower-detail";
    }
}
