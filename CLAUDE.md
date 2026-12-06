# Shop

Мульти-модульный Maven-проект (Spring Boot 3.5, Java 21): common, auth, cart, data, gateway, product, shipping, warehouse + client (Vite/React) и nginx. Секреты (`environment/.env`, crt/key) и `prod.docker-compose.yml` в git не хранятся — живут на сервере в `/var/Shop/`.

## Deploy Configuration (configured by /setup-deploy)
- Platform: custom — GitHub Actions + self-hosted runner на сервере (109.172.114.250), деплой через docker compose (без Kubernetes/Helm)
- Production URL: http://109.172.114.250
- Deploy workflow: .github/workflows/ci-cd.yml
- Deploy status command: `curl -s -o /dev/null -w '%{http_code}' http://109.172.114.250/auth/healthcheck`
- Merge method: merge
- Project type: web app
- Post-deploy health check: http://109.172.114.250/auth/healthcheck (5 попыток, затем откат из /var/Shop/backup_repo)

### Custom deploy hooks
- Pre-merge: `mvn -B package` + `docker build` всех образов (jobs test/build в ci-cd.yml)
- Deploy trigger: push в java-rewrite → job `deploy` → `bash deploy/deploy.sh deploy`
- Deploy status: статус GitHub Actions run (job `deploy`)
- Health check: http://109.172.114.250/auth/healthcheck

### PR-пайплайн
- PR (opened/synchronize/reopened): jobs test + build, без деплоя. Стенд обновляется пушем в java-rewrite.
- Jenkinsfile оставлен как референс; после проверки workflow можно удалить.
