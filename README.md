# Экзаменационная работа (RabbitMQ + PostgreSQL + ClickHouse)

Два Spring Boot сервиса:

- **ingest-service** — принимает события по HTTP и отправляет их в RabbitMQ в очередь `events.raw`.
- **processor-service** — слушает `events.raw`, сохраняет события в PostgreSQL и по запросу `/count` пишет агрегат (кол-во записей) в ClickHouse.

> Проект собран на **Java 17** и **Maven**.  
> Инфраструктура поднимается через **docker-compose**.

---

## 1) Структура репозитория

```
rksp_ekz/
 ├── shishkin-ingest-service/
 ├── shishkin-processor-service/
 ├── docker-compose.yml
 └── sql/
     ├── postgres/
     │   └── 01_postgres.sql
     └── clickhouse/
         └── 01_clickhouse.sql
```

---

## 2) Требования

- Docker + Docker Compose
- Java **17**
- (Опционально) Git Bash / PowerShell / CMD

---

## 3) Быстрый запуск (рекомендуемый порядок)

### Шаг 1. Поднять инфраструктуру

Из корня репозитория (там где `docker-compose.yml`):

```bash
docker compose up -d
```

Проверка, что контейнеры поднялись:

```bash
docker ps
```

Контейнеры:
- `rabbitmq`
- `postgres`
- `clickhouse`

> ⚠️ **SQL-скрипты** применяются автоматически через volume-монтаж папки `./sql/...` в контейнеры.  
> Если вы ранее поднимали контейнеры и таблицы не создались — пересоздайте с удалением volumes:
>
> ```bash
> docker compose down -v
> docker compose up -d
> ```

---

### Шаг 2. Запустить ingest-service

В отдельном терминале:

```bash
cd shishkin-ingest-service
./mvnw spring-boot:run
```

Сервис стартует на порту **8081**.

Swagger UI:
- http://localhost:8081/swagger-ui.html

---

### Шаг 3. Запустить processor-service

В отдельном терминале:

```bash
cd shishkin-processor-service
./mvnw spring-boot:run
```

Сервис стартует на порту **8082**.

Swagger UI:
- http://localhost:8082/swagger-ui.html

---

## 4) Доступы и порты

### RabbitMQ
- AMQP: `localhost:5672`
- UI: http://localhost:15672  
- Login/Password: `guest` / `guest`

Очередь:
- `events.raw` (создаётся приложениями автоматически)

### PostgreSQL
- Host: `localhost`
- Port: **5411** (проброшено в docker-compose как `5411:5432`)
- DB: `postgres`
- User/Password: `postgres` / `postgres`

### ClickHouse
- HTTP: `localhost:8123`
- Native: `localhost:9000`
- User/Password: `app` / `app`

Web UI (Play):
- http://localhost:8123/play

---

## 5) Схема БД

> В проекте используются **латинские** имена таблиц (так надёжнее для JDBC/ORM).

### PostgreSQL: таблица сырых событий заказов

Таблица: `raw_order_events`

Колонки:
- `id` (serial / int)
- `order_number` (varchar)
- `customer_phone` (varchar)
- `description` (text)
- `event_date` (timestamp)

SQL: `sql/postgres/01_postgres.sql`

---

### ClickHouse: таблица агрегатов

Таблица: `order_event_aggregates`

Колонки:
- `created_at` (DateTime)
- `record_count` (UInt64)

SQL: `sql/clickhouse/01_clickhouse.sql`

---

## 6) Сценарии проверки (как проверять преподавателю)

### Сценарий 1 (ingest-service → RabbitMQ → processor-service → PostgreSQL)

1) Отправить событие в ingest-service:

**Через Swagger**:  
`POST /api/v1/events` на http://localhost:8081/swagger-ui.html

**Или через curl:**
```bash
curl -X POST http://localhost:8081/api/v1/events \
  -H "Content-Type: application/json" \
  -d '{
        "orderNumber": "1001",
        "customerPhone": "+79991234567",
        "description": "test order"
      }'
```

Ожидаемый результат:
- HTTP ответ `202 Accepted`
- сообщение попадает в RabbitMQ очередь `events.raw`
- processor-service забирает сообщение и сохраняет запись в PostgreSQL `raw_order_events`

2) Проверить RabbitMQ:
- http://localhost:15672 → Queues → `events.raw`

3) Проверить PostgreSQL:

```bash
docker exec -it postgres psql -U postgres -d postgres -c "select * from raw_order_events order by id desc limit 5;"
```

---

### Сценарий 2 (POST /count → PostgreSQL count → ClickHouse insert)

1) Вызвать endpoint в processor-service:

**Через Swagger:**  
`POST /api/v1/events/count` на http://localhost:8082/swagger-ui.html

**Или через curl:**
```bash
curl -X POST http://localhost:8082/api/v1/events/count
```

Ожидаемый результат:
- HTTP ответ `200 OK`
- в теле ответа число — количество записей в `raw_order_events`
- в ClickHouse появляется новая запись в `order_event_aggregates`

2) Проверить ClickHouse:

```bash
docker exec -it clickhouse clickhouse-client
```

Далее в консоли ClickHouse:

```sql
SELECT *
FROM order_event_aggregates
ORDER BY created_at DESC
LIMIT 5;
```

---

## 7) Примечания

- Для обмена сообщениями между сервисами используется JSON (Jackson message converter), поэтому payload в очереди читаемый и не зависит от Java-serialization.
- Если при проверке не создаются таблицы — выполните пересоздание контейнеров с удалением volumes (`docker compose down -v`).

---

## 8) Что сдаётся

- исходный код в публичном репозитории
- данный README с инструкцией запуска и проверки
