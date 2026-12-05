package com.shop.common.web;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Разрешённые origin'ы для CORS.
 *
 * Заполняется из переменной окружения {@code ORIGIN_URLS}
 * (список через запятую) через relaxed binding: ORIGIN_URLS -> origin.urls.
 */
@ConfigurationProperties(prefix = "origin")
public record CorsProperties(List<String> urls) {

    public CorsProperties {
        urls = urls == null ? List.of() : urls;
    }
}
