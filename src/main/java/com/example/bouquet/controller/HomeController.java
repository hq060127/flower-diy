package com.example.bouquet.controller;

import com.example.bouquet.entity.Flower;
import com.example.bouquet.entity.Wrapping;
import com.example.bouquet.service.BouquetService;
import com.example.bouquet.service.FlowerService;
import com.example.bouquet.service.WrappingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class HomeController {

    private final FlowerService flowerService;
    private final WrappingService wrappingService;
    private final BouquetService bouquetService;

    public HomeController(FlowerService flowerService, WrappingService wrappingService,
                          BouquetService bouquetService) {
        this.flowerService = flowerService;
        this.wrappingService = wrappingService;
        this.bouquetService = bouquetService;
    }

    @GetMapping("/")
    public String home(@RequestParam(value = "denied", required = false) String denied, Model model) {
        List<Flower> flowers = flowerService.listActive();
        model.addAttribute("flowers", flowers.stream().limit(8).toList());
        List<Wrapping> wrappings = wrappingService.listActive();
        model.addAttribute("wrappings", wrappings.stream().limit(5).toList());
        model.addAttribute("showcase", bouquetService.recent());
        model.addAttribute("flowerCount", flowers.size());
        model.addAttribute("wrappingCount", wrappings.size());
        model.addAttribute("denied", denied != null);
        return "index";
    }
}
