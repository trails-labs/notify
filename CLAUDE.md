# CLAUDE.md — money-trails/notification service

Full project context and blueprint are in the **obsidian-vault** repo (sibling folder):
- `../obsidian-vault/CLAUDE.md` — warm-up context (read this first for full project understanding)
- `../obsidian-vault/MONEY_TRAILS_BLUEPRINT.md` — complete architecture and DB schemas

---

## This service: notification

**Port:** 8086
**GitHub repo:** `money-trails/notification`
**DB:** MongoDB — `notification_db` (port 27017)

### Responsibility
Consumes Kafka events from across the platform and sends alerts to the user via Email / SMS / In-App. Also runs a Quartz job daily at 8 AM to check upcoming investment maturities.

### MongoDB Collections
- `notifications` — full history of every notification sent (polymorphic payload per type)
- `notification_templates` — reusable email/SMS templates per notification type
- `user_preferences` — per-user channel preferences (email/SMS/push) and alert settings

### Kafka Topics Consumed
| Topic | What triggers |
|---|---|
| `investment-matured` | FD/bond maturity alert (N days before) |
| `budget-breached` | Monthly budget exceeded for a category |
| `goal-achieved` | Savings goal reached |
| `portfolio-stats-updated` | Weekly portfolio summary |
| `report-ready` | Monthly/annual report available |

### Quartz Scheduled Job
- Daily 8 AM — check `maturity_tracker` in portfolio service via Kafka event, send 30/7/1 day maturity alerts

### APIs
```
GET  /notifications               — user's notification history
PUT  /notifications/{id}/read     — mark as read
GET  /notifications/preferences   — get user alert preferences
PUT  /notifications/preferences   — update preferences
```

### Tech
- Spring Boot 3.x, Java 21 (virtual threads enabled)
- Spring Data MongoDB + Mongock (schema migrations)
- Spring Kafka (consumer)
- Quartz Scheduler
- SpringDoc OpenAPI (Swagger UI at /swagger-ui.html)
