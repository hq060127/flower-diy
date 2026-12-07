package com.example.bouquet.service;

import com.example.bouquet.entity.Bouquet;
import com.example.bouquet.entity.CartItem;
import com.example.bouquet.entity.Order;
import com.example.bouquet.entity.OrderItem;
import com.example.bouquet.entity.User;
import com.example.bouquet.entity.Wrapping;
import com.example.bouquet.repository.CartItemRepository;
import com.example.bouquet.repository.OrderRepository;
import com.example.bouquet.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final BouquetService bouquetService;

    public OrderService(OrderRepository orderRepository,
                        CartItemRepository cartItemRepository,
                        UserRepository userRepository,
                        BouquetService bouquetService) {
        this.orderRepository = orderRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.bouquetService = bouquetService;
    }

    /** 购物车结算：把购物车中的花束一次性发给商家 */
    @Transactional
    public Order createFromCart(Long userId, String receiver, String phone,
                                String address, String note) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("请先登录"));
        List<CartItem> cartItems = cartItemRepository.findByUserIdOrderByCreatedAtDesc(userId);
        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("购物车还是空的，先去搭配一束花吧");
        }
        validateAddress(receiver, phone, address);

        Order order = new Order();
        order.setUser(user);
        order.setOrderNo(nextOrderNo());
        order.setReceiver(receiver.trim());
        order.setPhone(phone.trim());
        order.setAddress(address.trim());
        order.setNote(note);
        order.setStatus(Order.STATUS_PENDING);

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem cartItem : cartItems) {
            Bouquet bouquet = cartItem.getBouquet();
            OrderItem item = snapshot(bouquet, cartItem.getQuantity());
            order.addItem(item);
            total = total.add(item.getSubtotal());
            bouquetService.markOrdered(bouquet);
            cartItemRepository.delete(cartItem);
        }
        order.setTotalAmount(total);
        return orderRepository.save(order);
    }

    /** 保存后一键发送给商家 */
    @Transactional
    public Order createFromBouquet(Long userId, Long bouquetId, String receiver, String phone,
                                   String address, String note, boolean removeFromCart) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("请先登录"));
        validateAddress(receiver, phone, address);
        Bouquet bouquet = bouquetService.getOwned(bouquetId, userId);

        Order order = new Order();
        order.setUser(user);
        order.setOrderNo(nextOrderNo());
        order.setReceiver(receiver.trim());
        order.setPhone(phone.trim());
        order.setAddress(address.trim());
        order.setNote(note);
        order.setStatus(Order.STATUS_PENDING);

        OrderItem item = snapshot(bouquet, 1);
        order.addItem(item);
        order.setTotalAmount(item.getSubtotal());

        bouquetService.markOrdered(bouquet);
        if (removeFromCart) {
            cartItemRepository.deleteByBouquetId(bouquetId);
        }
        return orderRepository.save(order);
    }

    private OrderItem snapshot(Bouquet bouquet, int quantity) {
        OrderItem item = new OrderItem();
        item.setBouquetId(bouquet.getId());
        item.setBouquetName(bouquet.getName());
        Wrapping wrapping = bouquet.getWrapping();
        item.setWrappingName(wrapping == null ? "无" : wrapping.getName());
        item.setComposition(bouquet.getComposition());
        item.setStemsSpec(bouquet.getStemsSpec());
        item.setCoverImage(bouquet.getCoverImage());
        item.setWrapColor(wrapping == null ? "#EADBC8" : wrapping.getWrapColor());
        item.setAccentColor(wrapping == null ? "#D8C3A5" : wrapping.getAccentColor());
        item.setRibbonColor(wrapping == null ? "#B08968" : wrapping.getRibbonColor());
        item.setCardCode(bouquet.getCardCode());
        item.setCardName(bouquet.getCardName());
        item.setCardPrice(bouquet.getCardPrice());
        item.setUnitPrice(bouquet.getTotalPrice());
        item.setQuantity(quantity);
        return item;
    }

    private void validateAddress(String receiver, String phone, String address) {
        if (receiver == null || receiver.isBlank()) {
            throw new IllegalArgumentException("请填写收货人姓名");
        }
        if (phone == null || !phone.trim().matches("1\\d{10}")) {
            throw new IllegalArgumentException("请填写正确的 11 位手机号");
        }
        if (address == null || address.trim().length() < 5) {
            throw new IllegalArgumentException("请填写详细收货地址");
        }
    }

    public List<Order> listMine(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Order getOwned(Long orderId, Long userId) {
        Order order = getRequired(orderId);
        if (!order.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("订单不存在或无权查看");
        }
        return order;
    }

    public Order getRequired(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("订单不存在"));
    }

    @Transactional
    public void updateStatus(Long orderId, String status) {
        Order order = getRequired(orderId);
        order.setStatus(status);
        orderRepository.save(order);
    }

    @Transactional
    public void cancel(Long orderId, Long userId) {
        Order order = getOwned(orderId, userId);
        if (!Order.STATUS_PENDING.equals(order.getStatus())) {
            throw new IllegalArgumentException("商家已接单，无法取消，请联系客服");
        }
        order.setStatus(Order.STATUS_CANCELLED);
        orderRepository.save(order);
    }

    private String nextOrderNo() {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "FD" + time + ThreadLocalRandom.current().nextInt(100, 999);
    }
}
