# Дизайн: переписывание Python-сервисов Shop на Java Spring Boot

Дата: 2026-12-06
Статус: черновик на согласование

## Замысел и почему

Пять бэкенд-сервисов проекта Shop (`auth`, `product`, `cart`, `shipping`, `warehouse`) написаны на Python (FastAPI) с большим количеством дублей, мёртвого кода и без тестов. Их нужно переписать на **Java Spring Boot** так, чтобы:

1. Сохранился весь внешний функционал (REST API для фронтенда через gateway).
2. Код был **образцово-идиоматичным Spring** — чистым, слоистым, без портирования костылей. Репозиторий становится учебным: по нему автор будет учиться писать тесты на Java (тесты — отдельный следующий этап, сейчас НЕ в объёме).
3. Известные баги старого кода не переносились, а чинились.

## Границы

### В объёме (переписываем)
- `auth` (порт 8002), `product` (8001), `cart` (8003), `warehouse` (8005), `shipping` (8006).

### НЕ в объёме (остаются как есть)
- Go-сервисы `data` (8004) и `gateway` (8000) — их контракты являются внешними ограничениями.
- React-фронтенд `client`.
- `nginx`, `Jenkinsfile`, инфраструктура docker-compose (файл перепишем под новые Dockerfiles, но форму деплоя сохраняем).
- Тесты — отдельный следующий этап (осознанно отложен).

### Анти-цели (что считаем провалом)
- Механический «зеркальный порт» питоньей структуры классов в Java.
- Изменение контрактов gateway ↔ сервисы ↔ БД так, что сломается фронтенд или Go-сервисы.
- Монолитизация: остаются 5 отдельных сервисов.
- Over-engineering: микросервисный «зоопарк» абстракций, генерик-репозитории, собственные фреймворки поверх Spring.

## Принятые технологические решения (решены в диалоге)

| Решение | Выбор |
|---|---|
| Язык / JDK | Java 21 (LTS) |
| Фреймворк | Spring Boot 3.5.x |
| Сборка | Maven, мульти-модульный проект |
| Доступ к БД | **Spring Data JPA напрямую в PostgreSQL** (не через HTTP к Go-`data`) |
| Миграции | Flyway, поверх существующей схемы (baseline) |
| API-доки | springdoc-openapi (аналог FastAPI /docs) |
| Валидация | `spring-boot-starter-validation` (Bean Validation) |
| JWT | jjwt (io.jsonwebtoken), HS256 — совместимо с текущими токенами |

## Контракты, которые нельзя ломать (внешние ограничения)

1. **Gateway (Go) → auth**: middleware gateway проверяет токен вызовом `GET /auth/info`, пересылая cookie. Значит Java-auth обязан:
   - читать JWT из cookie `access_token` **и** из `Authorization: Bearer ...`;
   - сохранять формат значения cookie: `"Bearer <jwt>"` (префикс внутри cookie), httponly;
   - сохранять claims: `sub` = username, `role`, `exp`; секрет `AUTH_SECRET_KEY`, алгоритм `AUTH_ALGORITHM` (HS256), TTL `AUTH_ACCESS_TOKEN_EXPIRE_MINUTES` — из тех же env-переменных;
   - эндпоинты: `POST /auth/register`, `POST /auth/login`, `POST /auth/logout`, `GET /auth/info`, `GET /auth/protected-route`, `GET /auth/healthcheck`.
2. **Gateway → cart**: gateway инжектит заголовок `X-User-Id`; cart доверяет ему (без собственной проверки токена).
3. **Go-`data` остаётся живым**: gateway ходит в него напрямую (`/auth/staff` → `/api/users/staff`), и он владеет таблицей `cart_items`. Java-auth и Java-product начинают писать в `users` / `product` напрямую через JPA — параллельные писатели в одну таблицу допустимы (схема не конфликтует).
4. **Имена env-переменных сохраняются** (`AUTH_SECRET_KEY`, `DATA_SERVICE_URL`, `ORIGIN_URLS`, `POSTGRES_*` и т.д.), чтобы docker-compose и `.env` менялись минимально. Неиспользуемые в Java-версии переменные (например `AUTH_SERVICE_URL` у cart) можно исключить.
5. **Порты сервисов сохраняются.**
6. **CORS**: те же `ORIGIN_URLS`, `allowCredentials=true` (cookie).

## Баги старого кода — чиним (осознанное отклонение от 1-в-1)

| # | Баг | Исправление в Java |
|---|---|---|
| 1 | `/auth/register` принимает `user_role` от клиента → эскалация привилегий | Роль принимается **только от уже аутентифицированного админа** (см. «Создание привилегированных пользователей») |
| 2 | `storage_rule_id` терялся при создании/обновлении товара (не было в DTO Go-`data`) | JPA-entity хранит `storage_rule_id`, create/update принимают и сохраняют его |
| 3 | Exception-middleware был не во всех сервисах → разные форматы 500 | Единый обработчик ошибок (RFC 7807 ProblemDetail) во всех 5 сервисах |
| 4 | Мёртвый код (дубли репозиториев, неиспользуемые клиенты, копипаста env.py) | Не переносится вообще |

База для порта — **ветка dev после слияния в main** (не старые ветки): например, cart в dev уже возвращает честный 404 при удалении чужого/несуществующего item.

### Сохранение видимых контрактов ответов (решено: да, 1-в-1)

Gateway проксирует тела сервисов без изменений, а фронтенд рендерит их дословно (`e.response?.data?.detail`, строки ошибок на русском). Поэтому:
- **Тексты сообщений** («Неверное имя пользователя или пароль», «Элемент корзины не найден», …) сохраняются дословно — это пользовательский контракт.
- **Формы ответов сохраняются**: `{message, user:{...}}` на register/login; `{"message": "Привет, X!"}` на protected-route; `{"status": "deleted"}` на удалениях warehouse; `{exists, id, name}` на `/product/verify/{name}`.
- Ошибки — ProblemDetail с полем `detail`, содержащим ровно прежний текст.

### Cookie (решено: реплицируем точно)

Session-cookie, только `httponly`, `path=/`, без Secure/SameSite/Max-Age (как сейчас, всё same-origin через nginx). Logout — `delete_cookie` с теми же атрибутами, что и установка — иначе сломается выход.

## Создание привилегированных пользователей (решено в диалоге)

Единственный путь создать админа/курьера/складского — сейчас POST `/auth/register` с `user_role` в теле (именно так работает AdminStaffPage во фронтенде). Функцию сохраняем, дыру закрываем:

- Анонимный запрос (нет валидного токена) или токен с ролью `client` → сервер **игнорирует** `user_role` из тела и создаёт `client`.
- Запрос с валидным токеном роли `admin` → `user_role` из тела принимается (админ создаёт персонал — текущее поведение админ-панели сохраняется, правки фронта не нужны).
- Auth проверяет токен **локально** (сам владеет секретом `AUTH_SECRET_KEY`), без HTTP-вызова gateway — это идиоматично и без циклических вызовов.

## Схема БД и миграции

- Одна общая БД PostgreSQL 13, схема `public`, соседствует с таблицами Go-`data`.
- **Данных сохранять не нужно (решено в диалоге)** — схема создаётся с нуля Flyway-миграциями Java-сервисов. Старый объём `db_data` не переносится.
- **Источник правды о структуре таблиц** — модели `create_all` в Python-сервисах и `database.InitCartItemsTable()` в Go-`data`:
  - `users` (auth), `product` (product), `cart_items` (**Go data — Java не трогает**), `warehouses`, `bin_locations`, `storage_rules`, `inventory_items`, `inventory_movements` (warehouse), `shipments`, `shipment_items` (shipping).
- Каждый Java-сервис несёт свои Flyway-миграции: `V1__init.sql` — полный DDL своих таблиц; последующие миграции — обычные.
- **Важно:** 5 сервисов на одной схеме → у каждого своё имя history-таблицы Flyway (`flyway_auth_history`, `flyway_product_history`, …), чтобы не конфликтовать.
- Таблицу `cart_items` Java-cart читает/пишет через JPA-entity, но DDL за неё не отвечает (owner — Go-`data`, который сам создаёт её при старте). Миграция cart — только регистрации своего history-слоя, без CREATE TABLE.

## Структура репозитория и модулей

Слияние: `dev` → `main` (fast-forward, конфликтов нет), затем ветка `java-rewrite` от `main`.

На ветке `java-rewrite` питоньи папки сервисов **заменяются** Java-модулями в тех же путях (история Python сохраняется в git):

```
pom.xml                 # родительский POM (Spring Boot parent, dependencyManagement)
common/                 # общий модуль: обработка ошибок (ProblemDetail), CORS, healthcheck-контроллер
auth/                   # Spring Boot модуль (Dockerfile, src/main/java, src/main/resources/db/migration)
product/
cart/
warehouse/
shipping/
docker-compose.yml      # пересобран под Java-сервисы (multistage maven→jre образы)
```

Общий модуль `common` — **минимальный**: только то, что реально дублируется (error handling, CORS-конфигуратор, healthcheck). Без генерик-абстракций.

### Слоистость каждого сервиса (идиома Spring)

```
presentation/   @RestController, @ConfigurationProperties, DTO (records), @ControllerAdvice
application/    @Service — бизнес-логика, без Spring Web и без JPA-типов в сигнатурах (маппинг в DTO)
domain/         модель предметной области + интерфейсы портов (по необходимости, без карго-культа)
infrastructure/ @Entity, JpaRepository, клиенты внешних систем, config
```

Прагматизм важнее догмы: для маленьких сервисов (cart) domain-слой не плодится, если он пустой.

### Детали по сервисам

- **auth**: Spring Security (только необходимое: фильтр JWT-куки для `/auth/info`, разрешить register/login/logout), bcrypt через `BCryptPasswordEncoder`, `User` entity → таблица `users`. Регистрация пишет в БД напрямую (раньше — HTTP к data). Логика ролей в register — по разделу «Создание привилегированных пользователей».
- **product**: CRUD + уникальность имени (проверка в сервисе + ограничение на уровне БД уже есть — unique index), `storageRuleId` в entity/DTO. Валидация полей через Bean Validation.
- **cart**: entity `CartItem` на таблицу `cart_items` (owner — Go data), merge-количества при `POST /cart/add`, ownership-проверки при update/delete, `X-User-Id` через HandlerInterceptor/аргумент-резолвер.
- **shipping**: entity `Shipment` + `ShipmentItem`, генерация tracking-кода (`SH` + 9 цифр) с ретраями на уникальность (до 10 попыток), PATCH статуса, фильтр по статусу. Статусы — строкой (enum не вводим: контракт свободной строки, но валидируем непустоту).
- **warehouse**: самый содержательный. Entities на 5 таблиц. Ключевая логика `/wms/commit`: `SELECT ... FOR UPDATE` через `@Lock(LockModeType.PESSIMISTIC_WRITE)` в репозитории, жадное распределение от самых полных бинов (ORDER BY quantity DESC), пред-проверка + повторная проверка внутри транзакции (`@Transactional`), запись в `inventory_movements`, rollback + 400 при нехватке посреди транзакции. `/wms/check` — агрегация `SUM` без блокировок. Наполнение бина при создании (inventory + movement «receipt») — в одной транзакции.

## Развёртывание

- Dockerfile на каждый сервис: multistage `maven:3.9-eclipse-temurin-21` → `eclipse-temurin:21-jre`, spring boot layer-джары.
- `docker-compose.yml`: те же имена сервисов, портов и сетей; Java-сервисы зависят от `db` (и `data` остаётся в компоуза для gateway). Порядок запуска упрощается (больше нет цепочки auth→data по HTTP).
- Jenkins **не настраиваем и не трогаем** (решено в диалоге): Dockerfiles — стандартные базовые образы без зеркал; вопрос CI откладывается.
- Проверка приёмки: `docker compose up` → смоук через gateway (register/login → cookie; создание персонала админом; product add/list с storage_rule_id; cart add/update/delete; wms check/commit; shipping create/status) + фронтенд-смоук в браузере (включая админ-панель).

## Что оставлено исполнителю (не решено на этом уровне)

- Точная настройка Spring Security в auth (какие бины, фильтр-чейн) — на усмотрение по идиомам Boot 3.5.
- Конкретные имена классов/пакетов (в рамках слоистой конвенции выше).
- Разбиение миграций baseline на файлы.
- CI (Jenkinsfile) править не нужно — он собирает compose, путь к compose-файлу проверяется на этапе приёмки.
