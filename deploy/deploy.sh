#!/usr/bin/env bash
# Деплой Shop на сервер через docker compose.
# Логика перенесена 1:1 из Jenkinsfile: бэкап -> env -> down -> up --build -> healthcheck -> rollback.
# Запускается на самом сервере (self-hosted GitHub Actions runner).
#
# Использование: bash deploy/deploy.sh deploy
# Ожидания:
#   - текущая директория = свежий checkout репозитория ($GITHUB_WORKSPACE)
#   - /var/Shop/environment  — секреты (.env, crt/key), не хранятся в git
#   - /var/Shop/prod.docker-compose.yml — боевой compose-файл (опционально; иначе берётся docker-compose.yml из репо)
#   - /var/Shop/backup_repo  — бэкап предыдущей версии (делает workflow перед checkout)
set -uo pipefail

DEPLOY_DIR="${DEPLOY_DIR:-/var/Shop}"
BACKUP_DIR="${BACKUP_DIR:-$DEPLOY_DIR/backup_repo}"
COMPOSE_FILE="${COMPOSE_FILE:-prod.docker-compose.yml}"
HEALTH_URL="${HEALTHCHECK_URL:-http://109.172.114.250/auth/healthcheck}"
HEALTH_TRIES="${HEALTH_TRIES:-12}"
HEALTH_WAIT_BEFORE="${HEALTH_WAIT_BEFORE:-45}"   # сервисы на стенде стартуют до ~100с (Flyway на свежей базе)
HEALTH_SLEEP="${HEALTH_SLEEP:-5}"

WORKSPACE="${GITHUB_WORKSPACE:-$(pwd)}"

rollback() {
    echo "DEPLOY:FAIL — попытка отката"
    if [ -d "$BACKUP_DIR" ]; then
        echo "Восстановление из $BACKUP_DIR"
        # .git не трогаем: workspace управляется actions/checkout
        (cd "$BACKUP_DIR" && tar -cf - --exclude=.git .) | tar -xf - -C "$WORKSPACE"
        # environment/ в бэкапе нет (бэкап делается до checkout) — берём с сервера
        rm -rf ./environment
        cp -r "$DEPLOY_DIR/environment" ./environment
        docker compose -f "$COMPOSE_FILE" up --build -d
        echo "Сбой новой версии, выполнен откат"
    else
        echo "Бэкап не найден, откат невозможен!"
        return 1
    fi
}

cmd_deploy() {
    cd "$WORKSPACE"

    # environment/ не в git — берём с сервера
    if [ -d "$DEPLOY_DIR/environment" ]; then
        rm -rf ./environment
        cp -r "$DEPLOY_DIR/environment" ./environment
    else
        echo "ERROR: $DEPLOY_DIR/environment не найден!"
        exit 1
    fi

    # боевой compose-файл: если своего нет — используем из репо
    if [ ! -f "./$COMPOSE_FILE" ]; then
        if [ -f "$DEPLOY_DIR/$COMPOSE_FILE" ]; then
            cp "$DEPLOY_DIR/$COMPOSE_FILE" ./
        else
            COMPOSE_FILE="docker-compose.yml"
            echo "prod.docker-compose.yml не найден, деплоим через docker-compose.yml из репо"
        fi
    fi

    echo "==> Остановка старых контейнеров"
    docker compose -f "$COMPOSE_FILE" down --remove-orphans || true

    # каталог должен существовать ДО старта nginx, иначе bind mount создаст пустой dir
    # и фронт будет 403, пока nginx не пересоздадут
    mkdir -p client/dist

    echo "==> Деплой: docker compose -f $COMPOSE_FILE up --build -d"
    if ! docker compose -f "$COMPOSE_FILE" up --build -d; then
        rollback || exit 1
        exit 1
    fi

    echo "==> Ждём ${HEALTH_WAIT_BEFORE}s перед healthcheck…"
    sleep "$HEALTH_WAIT_BEFORE"

    local i code
    for i in $(seq 1 "$HEALTH_TRIES"); do
        code=$(curl -s -o /dev/null -w '%{http_code}' --max-time 5 "$HEALTH_URL" || echo 000)
        if [ "$code" = "200" ]; then
            echo "Попытка #$i: OK — DEPLOY:OK"
            exit 0
        fi
        echo "Попытка #$i: ответ $code"
        sleep "$HEALTH_SLEEP"
    done

    echo "Ни одна из $HEALTH_TRIES попыток не вернула 200, откатываемся"
    rollback || exit 1
    exit 1
}

case "${1:-}" in
    deploy) cmd_deploy ;;
    rollback) rollback ;;
    *) echo "Использование: $0 {deploy|rollback}"; exit 2 ;;
esac
