package com.example.bouquet.service;

import com.example.bouquet.entity.Bouquet;
import com.example.bouquet.entity.BouquetItem;
import com.example.bouquet.entity.Flower;
import com.example.bouquet.entity.User;
import com.example.bouquet.entity.Wrapping;
import com.example.bouquet.repository.BouquetRepository;
import com.example.bouquet.repository.CartItemRepository;
import com.example.bouquet.repository.FlowerRepository;
import com.example.bouquet.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class BouquetService {

    /** 一束花最多支数 */
    public static final int MAX_STEMS = 30;
    /** 一种花材最多支数 */
    public static final int MAX_PER_FLOWER = 20;

    private final BouquetRepository bouquetRepository;
    private final FlowerRepository flowerRepository;
    private final UserRepository userRepository;
    private final CartItemRepository cartItemRepository;

    public BouquetService(BouquetRepository bouquetRepository,
                          FlowerRepository flowerRepository,
                          UserRepository userRepository,
                          CartItemRepository cartItemRepository) {
        this.bouquetRepository = bouquetRepository;
        this.flowerRepository = flowerRepository;
        this.userRepository = userRepository;
        this.cartItemRepository = cartItemRepository;
    }

    /**
     * 新建或修改一束 DIY 花束（价格全部由服务端按数据库实时计算）。
     */
    @Transactional
    public Bouquet save(Long ownerId, Long bouquetId, String name, String remark,
                        Long wrappingId, Wrapping wrapping, CardStyle card,
                        List<BouquetItemForm> forms) {
        if (forms == null || forms.isEmpty()) {
            throw new IllegalArgumentException("请至少挑选一种花材");
        }
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("请先登录"));

        Bouquet bouquet;
        if (bouquetId != null) {
            bouquet = bouquetRepository.findByIdAndOwnerId(bouquetId, ownerId)
                    .orElseThrow(() -> new IllegalArgumentException("花束不存在或无权修改"));
            if (Bouquet.STATUS_ORDERED.equals(bouquet.getStatus())) {
                throw new IllegalArgumentException("该花束已下单，请使用【再来一束】重新搭配");
            }
            bouquet.getItems().clear();
        } else {
            bouquet = new Bouquet();
            bouquet.setOwner(owner);
        }

        bouquet.setName(name == null || name.isBlank() ? "我的花束" : name.trim());
        bouquet.setRemark(remark == null ? null : remark.trim());
        bouquet.setWrapping(wrapping);
        bouquet.setCardCode(card == null ? null : card.code());
        bouquet.setCardName(card == null ? null : card.name());
        bouquet.setCardPrice(card == null ? null : card.price());

        // 同一种花材合并支数
        Map<Long, Integer> merged = new LinkedHashMap<>();
        for (BouquetItemForm form : forms) {
            if (form == null || form.flowerId() == null) {
                continue;
            }
            int qty = form.quantity() == null ? 0 : form.quantity();
            if (qty <= 0) {
                continue;
            }
            merged.merge(form.flowerId(), qty, Integer::sum);
        }
        if (merged.isEmpty()) {
            throw new IllegalArgumentException("请至少挑选一支花材");
        }

        BigDecimal total = BigDecimal.ZERO;
        int stems = 0;
        for (Map.Entry<Long, Integer> entry : merged.entrySet()) {
            Flower flower = flowerRepository.findById(entry.getKey())
                    .orElseThrow(() -> new IllegalArgumentException("花材不存在"));
            if (!Boolean.TRUE.equals(flower.getActive())) {
                throw new IllegalArgumentException("花材【" + flower.getName() + "】已下架，请重新选择");
            }
            int qty = Math.min(entry.getValue(), MAX_PER_FLOWER);
            if (flower.getStock() != null && flower.getStock() < qty) {
                throw new IllegalArgumentException("花材【" + flower.getName() + "】库存不足（剩余 "
                        + flower.getStock() + " 支）");
            }
            BouquetItem item = new BouquetItem();
            item.setFlower(flower);
            item.setQuantity(qty);
            item.setUnitPrice(flower.getPrice());
            bouquet.addItem(item);
            total = total.add(flower.getPrice().multiply(BigDecimal.valueOf(qty)));
            stems += qty;
        }
        if (stems > MAX_STEMS) {
            throw new IllegalArgumentException("一束花最多 " + MAX_STEMS + " 支，请适当减少数量");
        }
        if (wrapping != null) {
            total = total.add(wrapping.getPrice());
        }
        if (card != null) {
            total = total.add(card.price());
        }

        bouquet.setTotalPrice(total);
        bouquet.setTotalStems(stems);
        bouquet.setUpdatedAt(LocalDateTime.now());
        bouquet.setCoverImage(bouquet.getItems().get(0).getFlower().getCloseImageUrl() != null
                ? bouquet.getItems().get(0).getFlower().getCloseImageUrl()
                : bouquet.getItems().get(0).getFlower().getImageUrl());
        return bouquetRepository.save(bouquet);
    }

    /** 从已有花束复制搭配，用于【再来一束】 */
    public List<BouquetItemForm> toForms(Bouquet bouquet) {
        List<BouquetItemForm> forms = new ArrayList<>();
        for (BouquetItem item : bouquet.getItems()) {
            forms.add(new BouquetItemForm(item.getFlower().getId(), item.getQuantity()));
        }
        return forms;
    }

    public List<Bouquet> listMine(Long ownerId) {
        return bouquetRepository.findByOwnerIdOrderByUpdatedAtDesc(ownerId);
    }

    public Page<Bouquet> pageMine(Long ownerId, int page, int size) {
        return bouquetRepository.findByOwnerId(ownerId, PageRequest.of(Math.max(page, 0), size));
    }

    public Bouquet getOwned(Long id, Long ownerId) {
        return bouquetRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new IllegalArgumentException("花束不存在或无权查看"));
    }

    public Bouquet getRequired(Long id) {
        return bouquetRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("花束不存在"));
    }

    @Transactional
    public void delete(Long id, Long ownerId) {
        Bouquet bouquet = getOwned(id, ownerId);
        cartItemRepository.deleteByBouquetId(id);
        bouquetRepository.delete(bouquet);
    }

    @Transactional
    public void markOrdered(Bouquet bouquet) {
        bouquet.setStatus(Bouquet.STATUS_ORDERED);
        bouquet.setUpdatedAt(LocalDateTime.now());
        bouquetRepository.save(bouquet);
    }

    public long countMine(Long ownerId) {
        return bouquetRepository.countByOwner(ownerId);
    }

    public List<Bouquet> recent() {
        return bouquetRepository.findTop6ByOrderByIdDesc();
    }
}
