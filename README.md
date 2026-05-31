# OtpGuard

Сервис подтверждения действий одноразовыми кодами (OTP). Стек: **Java 21**, **Spring Boot 4**, **PostgreSQL 17**, **JDBC**, **JWT**.

## Слои приложения

| Слой          | Пакет                            | Описание                                                             |
|---------------|----------------------------------|----------------------------------------------------------------------|
| API           | `ru.alexey.otpguard.api`         | REST-эндпоинты, DTO запросов/ответов, фильтр логов, обработка ошибок |
| Бизнес-логика | `ru.alexey.otpguard.application` | Регистрация, аутентификация, выпуск и проверка кодов, админ-операции |
| Хранилище     | `ru.alexey.otpguard.persistence` | JDBC-репозитории для пользователей и OTP                             |
| Модель        | `ru.alexey.otpguard.core`        | Роли, статусы, каналы доставки                                       |
| Доставка      | `ru.alexey.otpguard.outbound`    | Почта, SMS (SMPP), Telegram, файл                                    |
| Авторизация   | `ru.alexey.otpguard.auth`        | JWT: выпуск, проверка, фильтр                                        |
| Настройки     | `ru.alexey.otpguard.setup`       | Security, properties, OpenAPI                                        |
| Фон           | `ru.alexey.otpguard.maintenance` | Очистка просроченных кодов                                           |

## Что понадобится

- JDK 21
- Docker (для PostgreSQL, Flyway и SMPP-эмулятора)

## Запуск окружения

Поднять базу, миграции и SMS-шлюз:

```bash
docker compose up -d
```

| Контейнер     | Порт       | Роль                                               |
|---------------|------------|----------------------------------------------------|
| `og-postgres` | 5432       | БД `otpguard` (user/pass: `guard`/`guard`)         |
| `og-flyway`   | —          | SQL-миграции из `src/main/resources/db/migration/` |
| `og-smpp`     | 2775, 8989 | SMPP-эмулятор, web UI: http://localhost:8989       |

Повторный прогон миграций:

```bash
docker compose up schema-migrate
```

Параметры SMPP в [`application.yml`](src/main/resources/application.yml) (`smpp-gateway.*`) согласованы с [`docker/sms-emulator/gateway.properties`](docker/sms-emulator/gateway.properties).

## Запуск приложения

```bash
./gradlew bootRun
```

Приложение слушает **http://localhost:8081**.

Подключение к БД по умолчанию: `jdbc:postgresql://localhost:5432/otpguard`.

## Конфигурация (`application.yml`)

| Секция | Назначение |
|--------|------------|
| `auth.token.*` | Секрет и время жизни JWT |
| `code-file.path` | Файл для канала `FILE` |
| `verification.maintenance.stale-scan-ms` | Интервал пометки просроченных кодов |
| `smpp-gateway.*` | Подключение к SMPP-эмулятору |
| `mail-channel.*` | SMTP для email-канала |
| `bot-api.bot-token` | Telegram Bot API |

## HTTP API

Базовый префикс: `/api/v1`

**Без авторизации**

| Метод | Путь | Описание |
|-------|------|----------|
| POST | `/auth/register` | Регистрация (`login`, `password`, `role`, опционально контакты). Только один `ADMIN`. |
| POST | `/auth/login` | Вход → `accessToken`, `expiresInSeconds` |

**Пользователь (JWT с ролью USER)**

| Метод | Путь | Описание |
|-------|------|----------|
| POST | `/otp/generate` | Выпуск OTP (`operationId`, `channel`, опционально `destination`) |
| POST | `/otp/validate` | Проверка кода (`operationId`, `code`) |

**Администратор (JWT с ролью ADMIN)**

| Метод | Путь | Описание |
|-------|------|----------|
| PUT | `/admin/otp-config` | TTL и длина кода |
| GET | `/admin/users` | Список пользователей (без админов) |
| DELETE | `/admin/users/{id}` | Удаление пользователя |

## Swagger

- UI: http://localhost:8081/swagger-ui.html
- JSON: http://localhost:8081/v3/api-docs

1. Зарегистрируйте пользователя и выполните login.
2. **Authorize** → `Bearer <token>`.
3. Вызывайте методы OTP (USER) или Admin (ADMIN).

Пример генерации через файл:

```json
{
  "operationId": "demo-1",
  "channel": "FILE"
}
```

## Тесты

```bash
./gradlew test
```

Юнит-тесты (Mockito, без Docker):

- `AccountOperationsTest`
- `VerificationOperationsTest`
- `BackofficeOperationsTest`
- `DeliveryTargetResolverTest`
- `AccessTokenProviderTest`

## Безопасность

- Замените `auth.token.signing-key` в production.
- Пароли — BCrypt; OTP хранятся как BCrypt-хеши.
