# notify

Money Trails notification service: consumes the platform's Kafka events and alerts the user by email, SMS or in-app
message. A daily job (08:00) sends upcoming investment maturity alerts.

| | |
|---|---|
| Stack | Java · Spring Boot · Kafka · MongoDB (`notification_db`) |
| Port | 8086 |
| Events | `investment-matured` · `budget-breached` · `goal-achieved` · `portfolio-stats-updated` · `report-ready` |

## API
```
GET  /notifications               a user's notification history
PUT  /notifications/{id}/read     mark one as read
GET  /notifications/preferences   the user's alert preferences
PUT  /notifications/preferences   update them
```

## Run locally
```bash
docker compose up -d     # Kafka + MongoDB (compose.yaml)
./mvnw spring-boot:run
```

Architecture and the other Money Trails services: the `obsidian-vault` repo (`MONEY_TRAILS_BLUEPRINT.md`).
