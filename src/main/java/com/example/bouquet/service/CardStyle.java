package com.example.bouquet.service;

import java.math.BigDecimal;

/**
 * 贺卡款式（可选加在花束上）。
 */
public record CardStyle(String code, String name, String tagline, BigDecimal price) {
}
