package com.shop.shipping;

import com.shop.common.error.GlobalExceptionHandler;
import com.shop.common.health.HealthController;
import com.shop.common.web.CommonCorsConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

/**
 * Точка входа Java-версии сервиса shipping (порт 8006).
 *
 * Классы общего модуля (CORS, обработчик ошибок, healthcheck) не сканируются
 * автоконфигурацией по пакету com.shop.shipping, поэтому подключаются через @Import.
 */
@SpringBootApplication
@Import({CommonCorsConfig.class, GlobalExceptionHandler.class, HealthController.class})
public class ShippingApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShippingApplication.class, args);
    }
}
