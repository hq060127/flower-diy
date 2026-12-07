package com.example.bouquet.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * 包装袋：不同材质、不同颜色的包装，供顾客搭配选择。
 */
@Entity
@Table(name = "wrapping")
public class Wrapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String name;

    /** 材质风格：牛皮纸 / 雾面纸 / 网纱 / 礼盒 / 手提袋 ... */
    @Column(length = 30)
    private String style;

    @Column(length = 30)
    private String color;

    /** 包装袋主色，前端用于实时渲染 */
    @Column(length = 20)
    private String wrapColor = "#EADBC8";

    /** 包装袋辅色（折边/阴影） */
    @Column(length = 20)
    private String accentColor = "#D8C3A5";

    /** 丝带颜色 */
    @Column(length = 20)
    private String ribbonColor = "#B08968";

    /** 包装价格（元） */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price = BigDecimal.ZERO;

    @Column(length = 300)
    private String description;

    @Column(nullable = false)
    private Boolean active = true;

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

    public String getStyle() {
        return style;
    }

    public void setStyle(String style) {
        this.style = style;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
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

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
