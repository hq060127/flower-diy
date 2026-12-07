package com.example.bouquet.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 可选的贺卡款式（不加贺卡即不选）。
 */
@Component
public class CardCatalog {

    private final List<CardStyle> options = List.of(
            new CardStyle("classic", "经典烫金卡", "米白纸 · 烫金边", new BigDecimal("6.00")),
            new CardStyle("romantic", "粉调花语卡", "樱花粉 · 手写体", new BigDecimal("8.00")),
            new CardStyle("kraft", "牛皮手写卡", "原木牛皮 · 麻绳", new BigDecimal("5.00")),
            new CardStyle("festival", "节日红卡", "暗红 · 金色印花", new BigDecimal("8.00")),
            new CardStyle("minimal", "极简白卡", "纯白 · 银线", new BigDecimal("6.00"))
    );

    public List<CardStyle> options() {
        return options;
    }

    /** 按编码查找款式，未选择/非法编码返回 null */
    public CardStyle find(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        for (CardStyle option : options) {
            if (option.code().equals(code.trim())) {
                return option;
            }
        }
        return null;
    }
}
