package com.shop.common.health;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Healthcheck всех сервисов: {@code GET <app.healthcheck-path>/healthcheck} -> "ok".
 *
 * Префикс задаётся в application.yml сервиса (например {@code app.healthcheck-path: /auth}).
 */
@RestController
public class HealthController {

    @GetMapping("${app.healthcheck-path:}/healthcheck")
    public String healthcheck() {
        return "ok";
    }
}
