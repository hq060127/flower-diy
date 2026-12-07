package com.example.bouquet.service;

import com.example.bouquet.entity.Bouquet;
import com.example.bouquet.entity.CartItem;
import com.example.bouquet.entity.User;
import com.example.bouquet.repository.CartItemRepository;
import com.example.bouquet.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final BouquetService bouquetService;

    public CartService(CartItemRepository cartItemRepository,
                       UserRepository userRepository,
                       BouquetService bouquetService) {
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.bouquetService = bouquetService;
    }

    /** 加入购物车：同一束花重复加入时累加数量 */
    @Transactional
    public CartItem add(Long userId, Long bouquetId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("请先登录"));
        Bouquet bouquet = bouquetService.getOwned(bouquetId, userId);
        CartItem item = cartItemRepository.findByUserIdAndBouquetId(userId, bouquetId)
                .orElseGet(() -> {
                    CartItem created = new CartItem();
                    created.setUser(user);
                    created.setBouquet(bouquet);
                    created.setQuantity(0);
                    return created;
                });
        item.setQuantity(Math.min(item.getQuantity() + 1, 9));
        return cartItemRepository.save(item);
    }

    /** 直接加入指定数量（立即下单后回填购物车场景不使用，保留给页面表单） */
    @Transactional
    public CartItem add(Long userId, Long bouquetId, int quantity) {
        CartItem item = add(userId, bouquetId);
        item.setQuantity(Math.max(1, Math.min(quantity, 9)));
        return cartItemRepository.save(item);
    }

    public List<CartItem> list(Long userId) {
        return cartItemRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public void updateQuantity(Long userId, Long itemId, int quantity) {
        CartItem item = getRequired(userId, itemId);
        item.setQuantity(Math.max(1, Math.min(quantity, 9)));
        cartItemRepository.save(item);
    }

    @Transactional
    public void remove(Long userId, Long itemId) {
        CartItem item = getRequired(userId, itemId);
        cartItemRepository.delete(item);
    }

    @Transactional
    public void clear(Long userId) {
        cartItemRepository.deleteAll(cartItemRepository.findByUserIdOrderByCreatedAtDesc(userId));
    }

    public CartItem getRequired(Long userId, Long itemId) {
        return cartItemRepository.findByIdAndUserId(itemId, userId)
                .orElseThrow(() -> new IllegalArgumentException("购物车条目不存在"));
    }

    public BigDecimal total(List<CartItem> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : items) {
            total = total.add(item.getBouquet().getTotalPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        return total;
    }

    public int totalQuantity(List<CartItem> items) {
        return items.stream().mapToInt(CartItem::getQuantity).sum();
    }

    public long count(Long userId) {
        return cartItemRepository.countByUserId(userId);
    }
}
