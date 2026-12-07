package com.example.bouquet.controller;

import com.example.bouquet.entity.Bouquet;
import com.example.bouquet.entity.Flower;
import com.example.bouquet.entity.Order;
import com.example.bouquet.entity.User;
import com.example.bouquet.entity.Wrapping;
import com.example.bouquet.repository.BouquetItemRepository;
import com.example.bouquet.repository.BouquetRepository;
import com.example.bouquet.repository.OrderRepository;
import com.example.bouquet.repository.UserRepository;
import com.example.bouquet.service.FlowerService;
import com.example.bouquet.service.OrderService;
import com.example.bouquet.service.UserService;
import com.example.bouquet.service.WrappingService;
import jakarta.servlet.http.HttpSession;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final FlowerService flowerService;
    private final WrappingService wrappingService;
    private final OrderService orderService;
    private final UserService userService;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final BouquetRepository bouquetRepository;
    private final BouquetItemRepository bouquetItemRepository;

    public AdminController(FlowerService flowerService, WrappingService wrappingService,
                           OrderService orderService, UserService userService,
                           UserRepository userRepository, OrderRepository orderRepository,
                           BouquetRepository bouquetRepository, BouquetItemRepository bouquetItemRepository) {
        this.flowerService = flowerService;
        this.wrappingService = wrappingService;
        this.orderService = orderService;
        this.userService = userService;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.bouquetRepository = bouquetRepository;
        this.bouquetItemRepository = bouquetItemRepository;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("userCount", userRepository.count());
        model.addAttribute("customerCount", userRepository.countByRole(User.ROLE_CUSTOMER));
        model.addAttribute("flowerCount", flowerService.countActive());
        model.addAttribute("wrappingCount", wrappingService.countActive());
        model.addAttribute("bouquetCount", bouquetRepository.count());
        model.addAttribute("orderCount", orderRepository.count());
        model.addAttribute("pendingCount", orderRepository.countByStatus(Order.STATUS_PENDING));
        model.addAttribute("makingCount", orderRepository.countByStatus(Order.STATUS_MAKING));
        model.addAttribute("shippedCount", orderRepository.countByStatus(Order.STATUS_SHIPPED));
        model.addAttribute("revenue", orderRepository.totalRevenue());
        model.addAttribute("topFlowers", bouquetItemRepository.topFlowers().stream().limit(6).toList());
        model.addAttribute("recentOrders", orderRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 5)).getContent());
        model.addAttribute("recentBouquets", bouquetRepository.findTop6ByOrderByIdDesc());
        model.addAttribute("active", "dashboard");
        return "admin/dashboard";
    }

    // ---------------- 花材 CRUD ----------------

    @GetMapping("/flowers")
    public String flowers(@RequestParam(value = "page", defaultValue = "1") int page,
                          @RequestParam(value = "keyword", required = false) String keyword,
                          @RequestParam(value = "category", required = false) String category,
                          Model model) {
        Page<Flower> flowers = flowerService.searchAll(keyword, category, page - 1, 10);
        if (flowers.getTotalPages() > 0 && page > flowers.getTotalPages()) {
            flowers = flowerService.searchAll(keyword, category, flowers.getTotalPages() - 1, 10);
        }
        model.addAttribute("flowers", flowers);
        model.addAttribute("categories", flowerService.categories());
        model.addAttribute("keyword", keyword);
        model.addAttribute("category", category);
        model.addAttribute("active", "flowers");
        return "admin/flowers";
    }

    @GetMapping("/flowers/new")
    public String newFlower(Model model) {
        Flower flower = new Flower();
        flower.setActive(true);
        flower.setStock(100);
        flower.setPrice(new BigDecimal("10.00"));
        model.addAttribute("flower", flower);
        model.addAttribute("imageOptions", imageOptions());
        model.addAttribute("categories", flowerService.categories());
        model.addAttribute("active", "flowers");
        return "admin/flower-form";
    }

    @GetMapping("/flowers/{id}/edit")
    public String editFlower(@PathVariable Long id, Model model) {
        model.addAttribute("flower", flowerService.getRequired(id));
        model.addAttribute("imageOptions", imageOptions());
        model.addAttribute("categories", flowerService.categories());
        model.addAttribute("active", "flowers");
        return "admin/flower-form";
    }

    @PostMapping("/flowers/save")
    public String saveFlower(@RequestParam(value = "id", required = false) Long id,
                             @RequestParam String name,
                             @RequestParam(required = false) String category,
                             @RequestParam(required = false) String color,
                             @RequestParam(required = false) String meaning,
                             @RequestParam(defaultValue = "0") BigDecimal price,
                             @RequestParam(defaultValue = "0") Integer stock,
                             @RequestParam(required = false) String imageUrl,
                             @RequestParam(required = false) String closeImageUrl,
                             @RequestParam(required = false) String description,
                             @RequestParam(defaultValue = "false") boolean active,
                             RedirectAttributes ra) {
        Flower form = new Flower();
        form.setId(id);
        form.setName(name);
        form.setCategory(category);
        form.setColor(color);
        form.setMeaning(meaning);
        form.setPrice(price);
        form.setStock(stock);
        form.setImageUrl(imageUrl);
        form.setCloseImageUrl(closeImageUrl);
        form.setDescription(description);
        form.setActive(active);
        try {
            flowerService.save(form);
            ra.addFlashAttribute("msg", "花材保存成功");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/flowers";
    }

    @PostMapping("/flowers/{id}/delete")
    public String deleteFlower(@PathVariable Long id, RedirectAttributes ra) {
        try {
            ra.addFlashAttribute("msg", flowerService.delete(id));
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/flowers";
    }

    // ---------------- 包装袋 CRUD ----------------

    @GetMapping("/wrappings")
    public String wrappings(Model model) {
        model.addAttribute("wrappings", wrappingService.listAll());
        model.addAttribute("active", "wrappings");
        return "admin/wrappings";
    }

    @GetMapping("/wrappings/new")
    public String newWrapping(Model model) {
        Wrapping wrapping = new Wrapping();
        wrapping.setActive(true);
        wrapping.setPrice(new BigDecimal("20.00"));
        model.addAttribute("wrapping", wrapping);
        model.addAttribute("active", "wrappings");
        return "admin/wrapping-form";
    }

    @GetMapping("/wrappings/{id}/edit")
    public String editWrapping(@PathVariable Long id, Model model) {
        model.addAttribute("wrapping", wrappingService.getRequired(id));
        model.addAttribute("active", "wrappings");
        return "admin/wrapping-form";
    }

    @PostMapping("/wrappings/save")
    public String saveWrapping(@RequestParam(value = "id", required = false) Long id,
                               @RequestParam String name,
                               @RequestParam(required = false) String style,
                               @RequestParam(required = false) String color,
                               @RequestParam(required = false) String wrapColor,
                               @RequestParam(required = false) String accentColor,
                               @RequestParam(required = false) String ribbonColor,
                               @RequestParam(defaultValue = "0") BigDecimal price,
                               @RequestParam(required = false) String description,
                               @RequestParam(defaultValue = "false") boolean active,
                               RedirectAttributes ra) {
        Wrapping form = new Wrapping();
        form.setId(id);
        form.setName(name);
        form.setStyle(style);
        form.setColor(color);
        form.setWrapColor(wrapColor);
        form.setAccentColor(accentColor);
        form.setRibbonColor(ribbonColor);
        form.setPrice(price);
        form.setDescription(description);
        form.setActive(active);
        try {
            wrappingService.save(form);
            ra.addFlashAttribute("msg", "包装袋保存成功");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/wrappings";
    }

    @PostMapping("/wrappings/{id}/delete")
    public String deleteWrapping(@PathVariable Long id, RedirectAttributes ra) {
        try {
            ra.addFlashAttribute("msg", wrappingService.delete(id));
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/wrappings";
    }

    // ---------------- 订单管理 ----------------

    @GetMapping("/orders")
    public String orders(@RequestParam(value = "page", defaultValue = "1") int page,
                         @RequestParam(value = "status", required = false) String status,
                         Model model) {
        Page<Order> orders = status == null || status.isBlank()
                ? orderRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(Math.max(page - 1, 0), 10))
                : orderRepository.findByStatus(status, PageRequest.of(Math.max(page - 1, 0), 10));
        model.addAttribute("orders", orders);
        model.addAttribute("status", status);
        model.addAttribute("active", "orders");
        return "admin/orders";
    }

    @GetMapping("/orders/{id}")
    public String orderDetail(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.getRequired(id));
        model.addAttribute("active", "orders");
        return "admin/order-detail";
    }

    @PostMapping("/orders/{id}/status")
    public String updateOrderStatus(@PathVariable Long id, @RequestParam String status,
                                    RedirectAttributes ra) {
        try {
            orderService.updateStatus(id, status);
            ra.addFlashAttribute("msg", "订单状态已更新");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/orders";
    }

    // ---------------- 顾客作品 ----------------

    @GetMapping("/bouquets")
    public String bouquets(@RequestParam(value = "page", defaultValue = "1") int page, Model model) {
        Page<Bouquet> bouquets = bouquetRepository.findAllByOrderByCreatedAtDesc(
                PageRequest.of(Math.max(page - 1, 0), 10));
        model.addAttribute("bouquets", bouquets);
        model.addAttribute("active", "bouquets");
        return "admin/bouquets";
    }

    // ---------------- 用户管理 ----------------

    @GetMapping("/users")
    public String users(@RequestParam(value = "page", defaultValue = "1") int page, Model model) {
        Page<User> users = userRepository.findAll(PageRequest.of(Math.max(page - 1, 0), 10));
        model.addAttribute("users", users);
        model.addAttribute("active", "users");
        return "admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String changeRole(@PathVariable Long id, @RequestParam String role,
                             HttpSession session, RedirectAttributes ra) {
        Long currentId = (Long) session.getAttribute("userId");
        if (currentId != null && currentId.equals(id)) {
            ra.addFlashAttribute("error", "不能修改自己的角色");
            return "redirect:/admin/users";
        }
        User user = userService.getRequired(id);
        user.setRole(User.ROLE_ADMIN.equals(role) ? User.ROLE_ADMIN : User.ROLE_CUSTOMER);
        userService.save(user);
        ra.addFlashAttribute("msg", "已修改【" + user.getUsername() + "】的角色为 " + user.getRoleText());
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        Long currentId = (Long) session.getAttribute("userId");
        if (currentId != null && currentId.equals(id)) {
            ra.addFlashAttribute("error", "不能删除当前登录的管理员账号");
            return "redirect:/admin/users";
        }
        try {
            userRepository.deleteById(id);
            ra.addFlashAttribute("msg", "用户已删除");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", "该用户已有花束或订单数据，暂不能删除");
        }
        return "redirect:/admin/users";
    }

    private List<String> imageOptions() {
        try {
            Resource[] resources = new PathMatchingResourcePatternResolver()
                    .getResources("classpath:static/images/flowers/*.jpg");
            return Arrays.stream(resources)
                    .map(r -> "/images/flowers/" + r.getFilename())
                    .sorted()
                    .toList();
        } catch (IOException e) {
            return List.of();
        }
    }
}
