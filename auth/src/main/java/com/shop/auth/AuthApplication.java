package com.shop.auth;

import com.shop.common.error.GlobalExceptionHandler;
import com.shop.common.health.HealthController;
import com.shop.common.web.CommonCorsConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

/**
 * Точка входа Java-версии сервиса auth (порт 8002).
 *
 * Классы общего модуля (CORS, обработчик ошибок, healthcheck) не сканируются
 * автоконфигурацией по пакету com.shop.auth, поэтому подключаются через @Import.
 */
@SpringBootApplication
@Import({CommonCorsConfig.class, GlobalExceptionHandler.class, HealthController.class})
public class AuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
    }
}
