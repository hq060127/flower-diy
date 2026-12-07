package com.example.bouquet.service;

/**
 * 前端提交的一种花材及支数。
 */
public record BouquetItemForm(Long flowerId, Integer quantity) {
}
