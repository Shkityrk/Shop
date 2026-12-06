# CI/CD (GitHub Actions + self-hosted runner)

## Как это работает

| Событие | Что происходит |
|---|---|
| Открытие/обновление PR | jobs `test` (mvn package) + `build` (docker build всех 9 образов). Без деплоя. |
| Мерж в main | те же jobs + job `deploy`: бэкап → `docker compose -f prod.docker-compose.yml up --build -d` → healthcheck → откат при сбое. |

Runner стоит прямо на сервере, поэтому деплой-джоба выполняется локально — SSH и внешний registry не нужны.

## Установка runner'а на сервер (один раз)

1. GitHub → репо **Settings → Actions → Runners → New self-hosted runner** → Linux x64.
2. Выполни показанные команды на сервере (пример):

```bash
mkdir actions-runner && cd actions-runner
# скачать архив по ссылке из UI (версия может отличаться)
curl -o actions-runner-linux-x64.tar.gz -L https://github.com/actions/runner/releases/download/v2.XXX.XXX/actions-runner-linux-x64-2.XXX.XXX.tar.gz
tar xzf actions-runner-linux-x64.tar.gz

./config.sh --url https://github.com/Shkityrk/Shop --token <TOKEN_ИЗ_UI>
# на вопрос про runner group / labels / work folder — Enter (labels: self-hosted)

# установка как сервис, чтобы переживал ребут:
sudo ./svc.sh install
sudo ./svc.sh start
```

3. Требования на сервере: Docker + пользователь runner'а в группе `docker` (`sudo usermod -aG docker <user>`), свободное место под образы и `~/.m2`.

## Что лежит на сервере (не в git)

- `/var/Shop/environment/` — `.env`, `shop.crt`, `shop.key` (копируется в checkout перед деплоем)
- `/var/Shop/prod.docker-compose.yml` — боевой compose-файл (копируется, если его нет в репо)
- `/var/Shop/backup_repo/` — бэкап предыдущей версии для отката (создаётся job'ом `deploy`)

## Ручной откат

```bash
cd <workspace runner'а>   # обычно ~/actions-runner/_work/Shop/Shop
bash deploy/deploy.sh rollback
```

## Первая проверка

1. Запуши ветку с этим workflow, открой PR — должны пройти jobs `test` и `build`.
2. Смержи в main — job `deploy` сделает деплой и healthcheck.
3. Убедись, что `http://109.172.114.250/auth/healthcheck` отвечает 200.
4. После успешного прогона Jenkins можно сносить (Jenkinsfile оставлен как референс).
