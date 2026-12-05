# Java Spring Rewrite Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking. One subagent per task; service tasks (3–7) are independent of each other and each is executed by its own subagent, sequentially (общий git-индекс — параллельные коммиты запрещены).

**Goal:** Заменить 5 Python-сервисов (auth, product, cart, warehouse, shipping) на идиоматичные Spring Boot сервисы с сохранением всех внешних контрактов (gateway, фронтенд, схема БД).

**Architecture:** Maven мульти-модульный проект: родительский POM + общий модуль `common` (обработка ошибок, CORS, healthcheck) + 5 Spring Boot сервисов. Каждый сервис — слои `presentation/application/infrastructure` (+ domain по необходимости), Spring Data JPA напрямую в PostgreSQL, Flyway-миграции с нуля. Go `data` и `gateway`, React `client` — без изменений.

**Tech Stack:** Java 21, Spring Boot 3.5.x, Maven, Spring Data JPA, Flyway, jjwt (io.jsonwebtoken) 0.12.x, springdoc-openapi 2.x, PostgreSQL 13.

**Spec:** `docs/superpowers/specs/2026-12-06-java-rewrite-design.md` — читается перед началом каждой задачи.

## Global Constraints

- Тесты в этой фазе НЕ пишутся (решение владельца; отдельный следующий этап). Верификация каждой задачи — сборка и, в конце, docker-compose смоук.
- Порты: auth=8002, product=8001, cart=8003, warehouse=8005, shipping=8006 (data=8004, gateway=8000 не меняются).
- Env-имена сохраняются: `POSTGRES_HOST/PORT/NAME/USER/PASSWORD`, `AUTH_SECRET_KEY`, `AUTH_ALGORITHM`, `AUTH_ACCESS_TOKEN_EXPIRE_MINUTES`, `ORIGIN_URLS` (запятая-разделённый список), `<SVC>_HTTP_HOST`, `<SVC>_HTTP_PORT` и т.п. Spring Boot читает их через relaxed binding системных переменных: env `ORIGIN_URLS` → свойство `origin.urls`.
- Cookie `access_token`: значение `"Bearer <jwt>"` (префикс внутри значения), httponly, session (без Max-Age/Secure/SameSite), `path=/`; logout — `delete_cookie` с теми же атрибутами.
- JWT: HS256, claims `sub`=username, `role`, `exp`.
- **Все тексты ответов и формы JSON копируются ДОСЛОВНО из Python-исходников** — каждый исполнитель обязан открыть соответствующие Python-файлы и перенести строки сообщений, имена полей и формы ответов байт-в-байт. Русские строки — это контракт фронтенда.
- Пакеты: `com.shop.common`, `com.shop.auth`, `com.shop.product`, `com.shop.cart`, `com.shop.warehouse`, `com.shop.shipping`.
- Структура пакета сервиса: `presentation/` (controllers, dto, advice), `application/` (services), `infrastructure/` (persistence entity+repository, config, security). Domain-слой заводить только если есть нетривиальная логика (warehouse `/wms/commit`).
- Цены — `BigDecimal`, колонка `DECIMAL(10,2)`. Timestamps — `Instant`/`OffsetDateTime`.
- Один общий PostgreSQL, схема `public`. У каждого сервиса своя Flyway history-таблица (`flyway_auth_history` и т.д., свойство `spring.flyway.table`).
- Jenkins и Go-сервисы не трогать. Фронтенд не трогать.

## Review Focus

1. **Дословность контрактов:** расхождение имени JSON-поля, текста ошибки или формы ответа с Python-версией — фронтенд молча ломается. Проверка — смоук-задача 8 (сравнение ответов gateway с ожидаемыми формами из Python-кода).
2. **JWT/cookie совместимость:** токен, выпущенный Java-auth, должен проходить `/auth/info`, а cookie — читаться gateway-миддлварью (префикс `Bearer ` внутри значения cookie, парсинг и из `Authorization`). Проверка — смоук-задача 8.
3. **WMS-транзакционность:** `/wms/commit` обязан быть атомарным — при нехватке посреди распределения откат всех списаний. Проверка — смоук-задача 8 (commit с заведомой нехваткой → `ok:false`, инвентарь не изменился).
4. **Flyway-конфликты:** 5 сервисов на одной схеме; если history-таблицы не разнесены — гонка при старте. Проверка — смоук-задача 8 (все 5 сервисов поднялись одновременно, в логах нет ошибок Flyway).
5. **cart без DDL:** Java-cart не должен создавать/менять `cart_items` (owner — Go data, у неё есть `created_at/updated_at`; Java-cart обязан сам проставлять `updatedAt` при PUT). Проверка — в задаче 5 (`spring.jpa.hibernate.ddl-auto=validate`).

---

### Task 1: Git — слияние dev→main и ветка java-rewrite

**Files:** нет новых; git-операции.

**Interfaces:** Produces: ветка `java-rewrite` от `main`, содержащая 5 коммитов dev.

- [ ] **Step 1:** `git checkout main && git merge --ff-only dev` — ожидается fast-forward без конфликтов (main не опережает dev).
- [ ] **Step 2:** `git push origin main` (если удалённый доступен; при отказе — продолжить локально и сообщить).
- [ ] **Step 3:** `git checkout -b java-rewrite` от main.
- [ ] **Step 4:** Коммит дизайн-дока и этого плана: `git add docs/ && git commit -m "docs: java-rewrite design and implementation plan"`.

### Task 2: Родительский POM + модуль common

**Files:**
- Create: `pom.xml` (корень репо, packaging=pom, parent=spring-boot-starter-parent:3.5.x)
- Create: `common/pom.xml`, `common/src/main/java/com/shop/common/…`

**Interfaces:**
- Produces (используется задачами 3–7):
  - `com.shop.common.error.NotFoundException(String message)` extends RuntimeException;
  - `com.shop.common.error.ForbiddenException(String message)`;
  - `com.shop.common.error.GlobalExceptionHandler` @RestControllerAdvice: `NotFoundException`→404, `ForbiddenException`→403, `MethodArgumentNotValidException`→400 (первое сообщение валидации в `detail`), `Exception`→500; тело — `ProblemDetail` (поле `detail` = сообщение — совпадает с FastAPI `{"detail": …}`);
  - `com.shop.common.web.CorsProperties` (@ConfigurationProperties `origin.urls`, List<String>) + `CommonCorsConfig`: CorsConfigurationSource с allowed origins, `allowCredentials=true`, `allowedMethods=*`, `allowedHeaders=*`;
  - `com.shop.common.health.HealthController`: `@GetMapping("${app.healthcheck-path:}/healthcheck")` → возвращает строку `"ok"`.

- [ ] **Step 1:** Родительский `pom.xml`: groupId `com.shop`, artifactId `shop-parent`, modules: `common` (сервисные модули добавляются своими задачами), `<java.version>21</java.version>`, dependencyManagement: jjwt (io.jsonwebtoken:jjwt-api/impl/jackson:0.12.6), springdoc-openapi-starter-webmvc-ui:2.8.x.
- [ ] **Step 2:** `common/pom.xml`: starter-web, starter-validation, annotation-processor для ConfigurationProperties.
- [ ] **Step 3:** Классы из Interfaces.
- [ ] **Step 4:** Проверка: `mvn -q -pl common -am package -DskipTests` из корня. Expected: BUILD SUCCESS.
- [ ] **Step 5:** `git add pom.xml common/ && git commit -m "feat(java): parent pom and shared common module"`.

### Task 3: Сервис auth (порт 8002)

**Files:**
- Create: `auth/pom.xml`, `auth/src/main/java/com/shop/auth/**`, `auth/src/main/resources/application.yml`, `auth/src/main/resources/db/migration/V1__init.sql`, `auth/Dockerfile` (переписать), `auth/.dockerignore`
- Delete: `auth/src`, `auth/pyproject.toml`, `auth/poetry.lock`, `auth/alembic`, `auth/alembic.ini`, `auth/prefill`

**Reference (читать до начала):** `auth/src/**` (Python), особенно роутеры, `application/services/`, `infrastructure/db/models/user_model.py`, `schemas/schemas.py`, `config/config.py` — оттуда берутся дословные строки сообщений и имена полей.

**Endpoints (все под `/auth`, дословные формы — из Python):**
- `POST /auth/register` → 200 `{message, user:{id, username, email, first_name, last_name, user_role}}`, устанавливает cookie; username/email занят → 400 (строки из Python).
- **Правило ролей (фикс бага):** `user_role` отсутствует/`"client"` → создаётся client. Если `user_role` ≠ client → запрос должен нести валидный JWT (cookie или Authorization) с `role=admin`, иначе роль игнорируется (создаётся client). Токен проверяется локально JwtService.
- `POST /auth/login` → та же форма ответа; неверные креды → 401 `{"detail": "Неверное имя пользователя или пароль"}` (строку сверить с Python).
- `POST /auth/logout` → удаляет cookie (те же атрибуты), без валидации токена.
- `GET /auth/info` → токен из cookie `access_token` (срез префикс `"Bearer "`) или `Authorization: Bearer`; декодирует, ищет user по `sub` (username); не найден/невалиден → 401 (строка из Python). Ответ UserOut.
- `GET /auth/protected-route` → та же проверка; ответ вида `{"message": "Привет, <username>!"}` — дословно из Python.
- `GET /auth/healthcheck` → `"ok"` (common HealthController, `app.healthcheck-path=/auth`).

**Entity `users` (V1__init.sql):** `id BIGSERIAL PK, first_name VARCHAR, last_name VARCHAR, username VARCHAR UNIQUE NOT NULL, email VARCHAR UNIQUE NOT NULL, hashed_password VARCHAR NOT NULL, user_role VARCHAR NOT NULL DEFAULT 'client'` (сверить длины/типы с Python-моделью).

**Ключевые классы:** `presentation/AuthController`, `presentation/dto` (records; имена полей как в Python), `application/AuthService`, `infrastructure/persistence/UserEntity`+`UserRepository`, `infrastructure/security/JwtService` (jjwt), `infrastructure/security/SecurityConfig` (stateless, csrf off, permitAll — проверки токенов в сервисе), `CookieHelper` (создание/удаление cookie `"Bearer <jwt>"`, httponly, path=/), `infrastructure/config` (`auth.secret-key`/`auth.algorithm`/`auth.access-token-expire-minutes` ← `AUTH_SECRET_KEY`/`AUTH_ALGORITHM`/`AUTH_ACCESS_TOKEN_EXPIRE_MINUTES`; datasource ← `${POSTGRES_HOST}` и т.п. в application.yml).

**Interfaces:** Produces: JWT-формат и `/auth/info` для gateway. Никаких исходящих HTTP-вызовов.

- [ ] **Step 1:** `git rm -r auth/src auth/pyproject.toml auth/poetry.lock auth/alembic auth/alembic.ini auth/prefill`.
- [ ] **Step 2:** pom.xml модуля: deps starter-web, starter-data-jpa, starter-validation, starter-security, flyway-core + flyway-database-postgresql, postgresql (runtime), jjwt (api+impl+jackson), springdoc, common.
- [ ] **Step 3:** application.yml: datasource `${POSTGRES_HOST}:${POSTGRES_PORT}/${POSTGRES_NAME}`, jpa `ddl-auto: validate`, flyway `table: flyway_auth_history`, server.port `${AUTH_HTTP_PORT:8002}`, auth.*, origin.urls `${ORIGIN_URLS}`.
- [ ] **Step 4:** V1__init.sql (DDL выше).
- [ ] **Step 5:** Реализовать классы (строки сообщений скопировать из Python-файлов до написания DTO).
- [ ] **Step 6:** `mvn -q -pl auth -am package -DskipTests` → BUILD SUCCESS.
- [ ] **Step 7:** Dockerfile: multistage `maven:3.9-eclipse-temurin-21` (build: копировать pom.xml + common/ + auth/, `mvn -q -pl auth -am package -DskipTests`) → `eclipse-temurin:21-jre`, ENTRYPOINT `java -jar`.
- [ ] **Step 8:** `git add -A auth/ && git commit -m "feat(java): rewrite auth service in Spring Boot"`.

### Task 4: Сервис product (порт 8001)

**Files:** Create `product/pom.xml`, `product/src/main/java/com/shop/product/**`, `product/src/main/resources/application.yml`, `product/src/main/resources/db/migration/V1__init.sql`, `product/Dockerfile`; Delete `product/src`, `product/__init__.py`, `product/pyproject.toml`, `product/poetry.lock`, `product/requirements.txt`, `product/scripts`.

**Reference:** `product/src/**` (Python) — дословные формы: `/product/info/{id}` → `{"product": {...}}`, `/product/verify/{name}` → `{exists, id, name}`; строки ошибок.

**Endpoints (под `/product`):** GET `/list?skip&limit`; POST `/add` (400 если имя занято); PUT `/update/{id}` (404 если нет; 400 если другое имя занято); GET `/verify/{name}`; GET `/info/{id}`; GET `/healthcheck` (`app.healthcheck-path=/product`).

**Фикс бага:** в Request-DTO add/update добавить `storage_rule_id` (Long, nullable) — сохраняется в entity и возвращается в ответах (доп. поле, назад-совместимо).

**Entity `product` (V1__init.sql):** `id BIGSERIAL PK, name VARCHAR UNIQUE NOT NULL, short_description TEXT, full_description TEXT, composition TEXT, weight FLOAT8, price DECIMAL(10,2), photo TEXT, storage_rule_id BIGINT NULL` (сверить с Python-моделью).

- [ ] **Step 1:** Удалить Python-артефакты (git rm).
- [ ] **Step 2:** pom.xml (как auth минус security/jjwt), application.yml (`PRODUCT_*`, flyway `flyway_product_history`).
- [ ] **Step 3:** V1__init.sql.
- [ ] **Step 4:** ProductController, dto records (snake_case поля как в Python, при необходимости `@JsonProperty`), ProductService (уникальность имени → 400/404 через common), ProductEntity, ProductRepository (`existsByNameIgnoreCase`-семантика как в Python — сверить).
- [ ] **Step 5:** `mvn -q -pl product -am package -DskipTests` → BUILD SUCCESS.
- [ ] **Step 6:** Dockerfile (как Task 3).
- [ ] **Step 7:** `git add -A product/ && git commit -m "feat(java): rewrite product service in Spring Boot"`.

### Task 5: Сервис cart (порт 8003)

**Files:** Create `cart/pom.xml`, `cart/src/main/java/com/shop/cart/**`, `cart/src/main/resources/application.yml`, `cart/src/main/resources/db/migration/V1__init.sql` (заглушка: `-- cart_items owned by Go data service`), `cart/Dockerfile`; Delete `cart/src`, `cart/pyproject.toml`, `cart/requirements.txt`.

**Reference:** `cart/src/**` (Python) — строки ошибок (401 без X-User-Id, 404 update/delete) и формы.

**Endpoints (под `/cart`):** GET `/cart` → список `{id, product_id, quantity, user_id}`; POST `/cart/add` → 201, merge: если у пользователя уже есть позиция с этим product_id → quantity складывается, иначе новая строка; PUT `/cart/update/{item_id}` → 200, set quantity, 404 если item не существует **или** чужой; DELETE `/cart/delete/{item_id}` → 204 / 404 (строки из dev-Python). GET `/cart/healthcheck`.

**Идентификация:** заголовок `X-User-Id` (инжектит gateway); отсутствует/не число → 401 через common-исключение (строки из Python).

**Entity `cart_items` (DDL НЕ создаётся — owner Go data):** `id BIGSERIAL PK, user_id BIGINT, product_id BIGINT, quantity INT DEFAULT 1, created_at, updated_at`. Entity-маппинг на колонки; `updated_at` проставляется при PUT. `ddl-auto: validate`.

- [ ] **Step 1:** Удалить Python-артефакты.
- [ ] **Step 2:** pom.xml, application.yml (`CART_*`, flyway `flyway_cart_history`), V1-заглушка.
- [ ] **Step 3:** CartController, dto (snake_case), CartService (merge add, ownership), CartItemEntity, CartItemRepository (`findByUserId`, `findByUserIdAndProductId`).
- [ ] **Step 4:** `mvn -q -pl cart -am package -DskipTests` → BUILD SUCCESS.
- [ ] **Step 5:** Dockerfile.
- [ ] **Step 6:** `git add -A cart/ && git commit -m "feat(java): rewrite cart service in Spring Boot"`.

### Task 6: Сервис warehouse (порт 8005)

**Files:** Create `warehouse/pom.xml`, `warehouse/src/main/java/com/shop/warehouse/**`, `warehouse/src/main/resources/application.yml`, `warehouse/src/main/resources/db/migration/V1__init.sql`, `warehouse/Dockerfile`; Delete `warehouse/src`, `warehouse/pyproject.toml`, `warehouse/requirements.txt`.

**Reference:** `warehouse/src/**` (Python) — 5 групп роутов, дословные ответы (`{"status": "deleted"}`, shortages-форма) и строки («Not enough quantity in source bin» и др.).

**Endpoints (под `/warehouse`):**
- `POST /warehouses/`, `GET /warehouses/`, `GET /warehouses/{id}` (404), `DELETE /warehouses/{id}` (404).
- `POST /storage-rules/`, `GET /storage-rules/`, `DELETE /storage-rules/{id}`.
- `POST /locations/bins` (404 если warehouse нет; опц. product_id+quantity → inventory_item + movement «receipt» в одной транзакции), `GET /locations/bins?warehouse_id=` (бин с product_id/quantity единственного inventory item), `DELETE /locations/bins/{bin_id}` (404).
- `POST /inventory/add` (404 warehouse/bin; upsert quantity+=; movement null→bin), `POST /inventory/move` (400 «Not enough quantity in source bin»; декремент источника, upsert приёмника, movement bin→bin), `GET /inventory/items?product_id&warehouse_id`, `GET /inventory/product/{product_id}/total` → `{product_id, total_quantity}`, `GET /inventory/totals`.
- `POST /wms/check` → `{ok, shortages:[{product_id, requested, available}]}` (SUM без блокировок).
- `POST /wms/commit` → пред-проверка; нехватка → `{ok:false, shortages, items:[]}` HTTP 200. Иначе **одна транзакция**: на каждый item `SELECT … FOR UPDATE` строк продукта (`@Lock(PESSIMISTIC_WRITE)`, `ORDER BY quantity DESC`), жадное списание от полных бинов, movement bin→null, allocations `[{warehouse_id, bin_id, deducted}]`; нехватка посреди → rollback + 400. Ответ `{ok:true, shortages:[], items:[{product_id, deducted, allocations}]}`.
- `GET /warehouse/healthcheck` (+ варианты из Python).

**Entities (V1__init.sql, сверить с Python-моделями):**
- `warehouses(id, name UNIQUE, address, working_hours)`
- `storage_rules(id, name UNIQUE, description, is_hazardous BOOL, is_oversized BOOL, temp_min FLOAT8, temp_max FLOAT8)`
- `bin_locations(id, warehouse_id FK→warehouses ON DELETE CASCADE, zone, aisle, rack, bin_code, storage_rule_id FK→storage_rules NULL)`
- `inventory_items(id, product_id BIGINT без FK, warehouse_id FK, bin_id FK, quantity INT DEFAULT 0)`
- `inventory_movements(id, product_id, from_warehouse_id FK NULL, to_warehouse_id FK NULL, from_bin_id FK NULL, to_bin_id FK NULL, quantity)`

- [ ] **Step 1:** Удалить Python-артефакты.
- [ ] **Step 2:** pom.xml, application.yml (`WAREHOUSE_*`, flyway `flyway_warehouse_history`), V1__init.sql.
- [ ] **Step 3:** 5 entities + repositories (включая locked-запрос с `@Lock(PESSIMISTIC_WRITE)` и сортировкой quantity desc).
- [ ] **Step 4:** Контроллеры/сервисы; `/wms/commit` — `application/WmsService` `@Transactional`, алгоритм распределения — отдельный чистый класс без Spring (главный учебный фрагмент).
- [ ] **Step 5:** `mvn -q -pl warehouse -am package -DskipTests` → BUILD SUCCESS.
- [ ] **Step 6:** Dockerfile.
- [ ] **Step 7:** `git add -A warehouse/ && git commit -m "feat(java): rewrite warehouse service in Spring Boot"`.

### Task 7: Сервис shipping (порт 8006)

**Files:** Create `shipping/pom.xml`, `shipping/src/main/java/com/shop/shipping/**`, `shipping/src/main/resources/application.yml`, `shipping/src/main/resources/db/migration/V1__init.sql`, `shipping/Dockerfile`; Delete `shipping/src`, `shipping/pyproject.toml`, `shipping/requirements.txt`.

**Reference:** `shipping/src/**` (Python) — формы ответов (list включает items), default status `"created"`.

**Endpoints (под `/shipping`):** GET `/list?skip&limit&status` (новейшие первыми, с items); POST `/shipping/` → tracking = `"SH" + 9 случайных цифр`, ретрай до 10 при коллизии, иначе 500; payload `{order_id, user_id, address, courier_id?, items:[{product_id, quantity}]}`; GET `/{tracking_code}` (404); PATCH `/{tracking_code}/status` (status и/или courier_id); GET `/shipping/healthcheck`.

**Entities:** `shipments(id, order_id BIGINT idx, user_id idx, address TEXT, tracking_code UNIQUE idx, status DEFAULT 'created', courier_id NULL idx, created_at, updated_at)`, `shipment_items(id, shipment_id FK CASCADE, product_id, quantity)`.

- [ ] **Step 1:** Удалить Python-артефакты.
- [ ] **Step 2:** pom.xml, application.yml (`SHIPPING_*`, flyway `flyway_shipping_history`), V1__init.sql.
- [ ] **Step 3:** Entities + ShipmentRepository (`existsByTrackingCode`, `findByTrackingCode`, list с опциональным статусом, новейшие первыми), ShipmentService (генерация кода с ретраями, creation + items в одной транзакции).
- [ ] **Step 4:** `mvn -q -pl shipping -am package -DskipTests` → BUILD SUCCESS.
- [ ] **Step 5:** Dockerfile.
- [ ] **Step 6:** `git add -A shipping/ && git commit -m "feat(java): rewrite shipping service in Spring Boot"`.

### Task 8: docker-compose + приёмка (смоук через gateway)

**Files:**
- Modify: `docker-compose.yml` — auth/product/cart/warehouse/shipping на новые Dockerfiles (context те же), убрать HTTP-цепочки `depends_on` (оставить db), имена/порты/сети/env_file сохранить; fresh volume.
- Create: `environment/.env` локально с тестовыми значениями, если отсутствует (НЕ коммитить — проверить .gitignore).

- [ ] **Step 1:** Переписать docker-compose.yml (data/gateway/nginx/client/db — без изменений).
- [ ] **Step 2:** `docker compose build` → все образы собрались.
- [ ] **Step 3:** `docker compose up -d` → контейнеры up; логи Java-сервисов без ошибок Flyway/JPA; у каждого своя history-таблица.
- [ ] **Step 4:** Смоук через gateway `http://localhost:8000` (curl):
  1. `POST /auth/register` анонимно с `user_role:"admin"` в теле → в ответе `user_role=="client"`; cookie установлен.
  2. Bootstrap первого админа SQL-апдейтом роли в БД; `POST /auth/register` с админ-cookie и `user_role:"courier"` → создан courier.
  3. `POST /auth/login` → 200 + cookie; `GET /auth/info` с cookie → UserOut; неверный пароль → 401 с точной строкой.
  4. `POST /product/add` с `storage_rule_id` → 200; `GET /product/list` → товар содержит `storage_rule_id`.
  5. `POST /cart/add`, `GET /cart`, `PUT /cart/update/{id}`, `DELETE /cart/delete/{id}` → повторный DELETE/чужой → 404.
  6. Warehouse: storage-rule → warehouse → bin с quantity; `/wms/check` ok; `/wms/commit` ok:true + allocations, инвентарь уменьшился, movements записаны; commit с завышенным количеством → ok:false, инвентарь не изменился.
  7. `POST /shipping/` → `SH#########`; GET по коду → 200; PATCH status → 200.
- [ ] **Step 5:** Исправить расхождения контрактов (имена полей/строки) до совпадения с Python; повторный смоук затронутых мест.
- [ ] **Step 6:** `git add docker-compose.yml && git commit -m "feat(java): docker-compose for Spring services"`.

### Task 9: Финальная ревизия ветки

- [ ] **Step 1:** Свежий ревьюер-субагент: diff `main..java-rewrite` против Global Constraints (дословность строк, нет тестов/правок фронта/Go, слоистость, нет мёртвого кода).
- [ ] **Step 2:** Исправить замечания, повторный смоук затронутых сервисов.
- [ ] **Step 3:** Отчёт: что готово, как поднять (`docker compose up`), известные отклонения.
