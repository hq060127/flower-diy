package com.example.bouquet.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * 订单明细：一束 DIY 花束的快照信息。
 */
@Entity
@Table(name = "order_item")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id")
    private Order order;

    /** 原花束 id，便于商家查看搭配 */
    private Long bouquetId;

    @Column(nullable = false, length = 80)
    private String bouquetName;

    @Column(length = 60)
    private String wrappingName;

    /** 花材组成，例如：红玫瑰 × 3、满天星 × 5 */
    @Column(length = 500)
    private String composition;

    @Column(length = 200)
    private String coverImage;

    /** 花材预览串：图片|颜色，用逗号分隔，前端据此还原成品花束 */
    @Column(length = 2000)
    private String stemsSpec;

    @Column(length = 20)
    private String wrapColor;

    @Column(length = 20)
    private String accentColor;

    @Column(length = 20)
    private String ribbonColor;

    /** 贺卡款式（未选则为空） */
    @Column(length = 30)
    private String cardCode;

    @Column(length = 60)
    private String cardName;

    @Column(precision = 10, scale = 2)
    private BigDecimal cardPrice;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice = BigDecimal.ZERO;

    @Column(nullable = false)
    private Integer quantity = 1;

    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Long getBouquetId() {
        return bouquetId;
    }

    public void setBouquetId(Long bouquetId) {
        this.bouquetId = bouquetId;
    }

    public String getBouquetName() {
        return bouquetName;
    }

    public void setBouquetName(String bouquetName) {
        this.bouquetName = bouquetName;
    }

    public String getWrappingName() {
        return wrappingName;
    }

    public void setWrappingName(String wrappingName) {
        this.wrappingName = wrappingName;
    }

    public String getComposition() {
        return composition;
    }

    public void setComposition(String composition) {
        this.composition = composition;
    }

    public String getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
    }

    public String getStemsSpec() {
        return stemsSpec;
    }

    public void setStemsSpec(String stemsSpec) {
        this.stemsSpec = stemsSpec;
    }

    public String getWrapColor() {
        return wrapColor;
    }

    public void setWrapColor(String wrapColor) {
        this.wrapColor = wrapColor;
    }

    public String getAccentColor() {
        return accentColor;
    }

    public void setAccentColor(String accentColor) {
        this.accentColor = accentColor;
    }

    public String getRibbonColor() {
        return ribbonColor;
    }

    public void setRibbonColor(String ribbonColor) {
        this.ribbonColor = ribbonColor;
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

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
