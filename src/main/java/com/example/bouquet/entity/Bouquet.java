package com.example.bouquet.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 顾客 DIY 搭配出的成品花束。
 */
@Entity
@Table(name = "bouquet")
public class Bouquet {

    public static final String STATUS_DRAFT = "DRAFT";
    public static final String STATUS_ORDERED = "ORDERED";

    /** 预览串中最多输出的支数 */
    private static final int MAX_SPEC_STEMS = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id")
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wrapping_id")
    private Wrapping wrapping;

    @OneToMany(mappedBy = "bouquet", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<BouquetItem> items = new ArrayList<>();

    @Column(length = 200)
    private String remark;

    /** 可选贺卡：款式编码 / 名称 / 价格，未选则为空 */
    @Column(length = 30)
    private String cardCode;

    @Column(length = 60)
    private String cardName;

    @Column(precision = 10, scale = 2)
    private BigDecimal cardPrice;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice = BigDecimal.ZERO;

    @Column(nullable = false)
    private Integer totalStems = 0;

    /** DRAFT 我的作品；ORDERED 已下单 */
    @Column(nullable = false, length = 20)
    private String status = STATUS_DRAFT;

    /** 封面图（第一支花材特写），用于列表展示 */
    @Column(length = 200)
    private String coverImage;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    public void addItem(BouquetItem item) {
        item.setBouquet(this);
        this.items.add(item);
    }

    public String getStatusText() {
        return STATUS_ORDERED.equals(status) ? "已下单" : "搭配草稿";
    }

    public String getComposition() {
        StringBuilder sb = new StringBuilder();
        for (BouquetItem item : items) {
            if (sb.length() > 0) {
                sb.append("、");
            }
            sb.append(item.getFlower().getName()).append(" × ").append(item.getQuantity());
        }
        return sb.toString();
    }

    /** 前端还原预览用的花材串：每支花一个“特写图|花色”，逗号分隔 */
    public String getStemsSpec() {
        StringBuilder sb = new StringBuilder();
        for (BouquetItem item : items) {
            String image = item.getFlower().getCloseImageUrl() != null
                    ? item.getFlower().getCloseImageUrl() : item.getFlower().getImageUrl();
            String token = image + "|" + (item.getFlower().getColor() == null ? "" : item.getFlower().getColor());
            for (int i = 0; i < Math.min(item.getQuantity(), MAX_SPEC_STEMS); i++) {
                if (sb.length() > 0) {
                    sb.append(",");
                }
                sb.append(token);
            }
        }
        return sb.toString();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public Wrapping getWrapping() {
        return wrapping;
    }

    public void setWrapping(Wrapping wrapping) {
        this.wrapping = wrapping;
    }

    public List<BouquetItem> getItems() {
        return items;
    }

    public void setItems(List<BouquetItem> items) {
        this.items = items;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getCardCode() {
        return cardCode;
    }

    public void setCardCode(String cardCode) {
        this.cardCode = cardCode;
    }

    public String getCardName() {
        return cardName;
    }

    public void setCardName(String cardName) {
        this.cardName = cardName;
    }

    public BigDecimal getCardPrice() {
        return cardPrice;
    }

    public void setCardPrice(BigDecimal cardPrice) {
        this.cardPrice = cardPrice;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public Integer getTotalStems() {
        return totalStems;
    }

    public void setTotalStems(Integer totalStems) {
        this.totalStems = totalStems;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
