package com.shop.warehouse;

import com.shop.common.error.GlobalExceptionHandler;
import com.shop.common.health.HealthController;
import com.shop.common.web.CommonCorsConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

/**
 * Точка входа Java-версии сервиса warehouse (порт 8005).
 *
 * Классы общего модуля (CORS, обработчик ошибок, healthcheck) не сканируются
 * автоконфигурацией по пакету com.shop.warehouse, поэтому подключаются через @Import.
 */
@SpringBootApplication
@Import({CommonCorsConfig.class, GlobalExceptionHandler.class, HealthController.class})
public class WarehouseApplication {

    public static void main(String[] args) {
        SpringApplication.run(WarehouseApplication.class, args);
    }
}
