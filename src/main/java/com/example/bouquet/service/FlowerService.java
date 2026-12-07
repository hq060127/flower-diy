package com.example.bouquet.service;

import com.example.bouquet.entity.Flower;
import com.example.bouquet.repository.BouquetItemRepository;
import com.example.bouquet.repository.FlowerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class FlowerService {

    private final FlowerRepository flowerRepository;
    private final BouquetItemRepository bouquetItemRepository;

    public FlowerService(FlowerRepository flowerRepository, BouquetItemRepository bouquetItemRepository) {
        this.flowerRepository = flowerRepository;
        this.bouquetItemRepository = bouquetItemRepository;
    }

    public List<Flower> listActive() {
        return flowerRepository.findByActiveTrueOrderByCategoryAscIdAsc();
    }

    public List<String> categories() {
        return flowerRepository.findCategories();
    }

    public Flower getRequired(Long id) {
        return flowerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("花材不存在或已被删除"));
    }

    public Flower getActive(Long id) {
        Flower flower = getRequired(id);
        if (!Boolean.TRUE.equals(flower.getActive())) {
            throw new IllegalArgumentException("花材【" + flower.getName() + "】已下架");
        }
        return flower;
    }

    /** 前台条件查询 + 分页 */
    public Page<Flower> search(String keyword, String category, BigDecimal minPrice, BigDecimal maxPrice,
                               int page, int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), size,
                Sort.by(Sort.Direction.ASC, "category").and(Sort.by("id")));
        return flowerRepository.search(blankToNull(keyword), blankToNull(category), minPrice, maxPrice, pageable);
    }

    /** 后台条件查询 + 分页 */
    public Page<Flower> searchAll(String keyword, String category, int page, int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), size, Sort.by(Sort.Direction.DESC, "id"));
        return flowerRepository.searchAll(blankToNull(keyword), blankToNull(category), pageable);
    }

    @Transactional
    public Flower save(Flower form) {
        if (form.getName() == null || form.getName().isBlank()) {
            throw new IllegalArgumentException("花材名称不能为空");
        }
        if (form.getPrice() == null || form.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("单支价格不能为负数");
        }
        Flower target;
        if (form.getId() != null) {
            target = getRequired(form.getId());
        } else {
            target = new Flower();
        }
        target.setName(form.getName().trim());
        target.setCategory(form.getCategory());
        target.setColor(form.getColor());
        target.setMeaning(form.getMeaning());
        target.setPrice(form.getPrice());
        target.setStock(form.getStock() == null ? 0 : form.getStock());
        target.setImageUrl(form.getImageUrl());
        target.setCloseImageUrl(form.getCloseImageUrl());
        target.setDescription(form.getDescription());
        target.setActive(form.getActive() == null || form.getActive());
        return flowerRepository.save(target);
    }

    /** 已被花束引用的花材不物理删除，改为下架，保证历史数据完整 */
    @Transactional
    public String delete(Long id) {
        Flower flower = getRequired(id);
        if (bouquetItemRepository.existsByFlowerId(id)) {
            flower.setActive(false);
            flowerRepository.save(flower);
            return "花材【" + flower.getName() + "】已被历史花束引用，已改为下架处理";
        }
        flowerRepository.delete(flower);
        return "花材【" + flower.getName() + "】已删除";
    }

    public long countActive() {
        return flowerRepository.countByActiveTrue();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
