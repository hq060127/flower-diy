package com.example.bouquet.service;

import com.example.bouquet.entity.Wrapping;
import com.example.bouquet.repository.BouquetRepository;
import com.example.bouquet.repository.WrappingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class WrappingService {

    private final WrappingRepository wrappingRepository;
    private final BouquetRepository bouquetRepository;

    public WrappingService(WrappingRepository wrappingRepository, BouquetRepository bouquetRepository) {
        this.wrappingRepository = wrappingRepository;
        this.bouquetRepository = bouquetRepository;
    }

    public List<Wrapping> listActive() {
        return wrappingRepository.findByActiveTrueOrderByPriceAsc();
    }

    public List<Wrapping> listAll() {
        return wrappingRepository.findAllByOrderByIdAsc();
    }

    public Wrapping getRequired(Long id) {
        return wrappingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("包装袋不存在或已被删除"));
    }

    public Wrapping getActive(Long id) {
        Wrapping wrapping = getRequired(id);
        if (!Boolean.TRUE.equals(wrapping.getActive())) {
            throw new IllegalArgumentException("包装袋【" + wrapping.getName() + "】已下架");
        }
        return wrapping;
    }

    @Transactional
    public Wrapping save(Wrapping form) {
        if (form.getName() == null || form.getName().isBlank()) {
            throw new IllegalArgumentException("包装袋名称不能为空");
        }
        if (form.getPrice() == null || form.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("包装价格不能为负数");
        }
        Wrapping target = form.getId() != null ? getRequired(form.getId()) : new Wrapping();
        target.setName(form.getName().trim());
        target.setStyle(form.getStyle());
        target.setColor(form.getColor());
        target.setWrapColor(defaultColor(form.getWrapColor(), "#EADBC8"));
        target.setAccentColor(defaultColor(form.getAccentColor(), "#D8C3A5"));
        target.setRibbonColor(defaultColor(form.getRibbonColor(), "#B08968"));
        target.setPrice(form.getPrice());
        target.setDescription(form.getDescription());
        target.setActive(form.getActive() == null || form.getActive());
        return wrappingRepository.save(target);
    }

    @Transactional
    public String delete(Long id) {
        Wrapping wrapping = getRequired(id);
        if (bouquetRepository.existsByWrappingId(id)) {
            wrapping.setActive(false);
            wrappingRepository.save(wrapping);
            return "包装袋【" + wrapping.getName() + "】已被花束引用，已改为下架处理";
        }
        wrappingRepository.delete(wrapping);
        return "包装袋【" + wrapping.getName() + "】已删除";
    }

    public long countActive() {
        return wrappingRepository.countByActiveTrue();
    }

    private String defaultColor(String color, String fallback) {
        return color == null || color.isBlank() ? fallback : color.trim();
    }
}
