# Bank System – Backend API

Пълно backend REST API приложение за банкова система, изградено с **Spring Boot 3** и **MySQL**.

---

## Технологии

| Технология              | Версия  |
|-------------------------|---------|
| Java                    | 21      |
| Spring Boot             | 3.3.0   |
| Spring Web (MVC)        | 3.3.0   |
| Spring Data JPA         | 3.3.0   |
| Spring Security         | 6.x     |
| JWT (jjwt)              | 0.11.5  |
| MySQL                   | 8.x     |
| Flyway                  | 9.x     |
| Lombok                  | latest  |
| Jakarta Validation      | 3.x     |
| SpringDoc OpenAPI       | 2.3.0   |
| JUnit 5 + Mockito       | latest  |

---

## Архитектура

```
src/main/java/com/example/bank_system/
├── config/           # SecurityConfig, CorsConfig, OpenApiConfig, DataSeeder
├── controller/       # REST контролери
├── dto/              # Data Transfer Objects (request / response)
│   ├── auth/
│   ├── client/
│   ├── account/
│   ├── loan/
│   └── repayment/
├── entity/           # JPA ентитети
├── enums/            # Enum типове
├── exception/        # Персонализирани изключения + GlobalExceptionHandler
├── mapper/           # Entity → DTO mappers
├── repository/       # Spring Data JPA репозитории
├── security/         # JwtService, JwtAuthenticationFilter, UserDetailsServiceImpl
└── service/          # Бизнес логика
```

---

## DB Схема

| Таблица                  | Описание                                   |
|--------------------------|--------------------------------------------|
| `users`                  | Потребители (ADMIN, EMPLOYEE, CLIENT)      |
| `clients`                | SINGLE_TABLE наследяване (INDIVIDUAL/COMPANY) |
| `client_profiles`        | Профил – свързва клиент с потребител       |
| `bank_accounts`          | Банкови сметки с IBAN                      |
| `loan_products`          | Видове кредити (CONSUMER, MORTGAGE)        |
| `loans`                  | Активни/изплатени кредити                  |
| `repayment_installments` | Анюитетни вноски по кредит                 |

---

## Бизнес логика

### Автентикация
- **POST /api/auth/register** – Регистрация (ADMIN/EMPLOYEE)
- **POST /api/auth/login** – Вход, връща JWT токен

### Клиенти
- При създаване на клиент → автоматично се генерира CLIENT потребител
- Генерираната парола се връща еднократно в response-а
- INDIVIDUAL: firstName, lastName, EGN (10 цифри)
- COMPANY: companyName, EIK (9 или 13 цифри), representativeName

### Банкови сметки
- IBAN се генерира автоматично (BG + 20 цифри)
- Забранени операции върху CLOSED сметки

### Кредити
- Проверка за maxAmount и maxTermMonths от продукта
- При отпускане → автоматично се генерира анюитетен погасителен план

### Погасителен план (анюитетен)
```
monthlyRate = annualInterestRate / 12 / 100
payment = principal * monthlyRate / (1 - (1 + monthlyRate)^(-months))
```
- В началото → повече лихва, по-малко главница
- Към края → повече главница, по-малко лихва
- При изплащане на всички вноски → Loan.status = PAID_OFF

---

## Как се стартира

### Предварителни изисквания
- Java 21+
- Maven 3.8+
- MySQL 8.x

### Стъпки

1. **Създай база данни:**
```sql
CREATE DATABASE bank_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. **Конфигурирай `application.properties`:**
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bank_system?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=ТвоятаПарола
jwt.secret=superSecretKeyThatIsLongEnough123456789
```

3. **Стартирай приложението:**
```bash
./mvnw spring-boot:run
```

4. **Swagger UI:** http://localhost:8080/swagger-ui.html

---

## Seed данни (при стартиране)

| Email                    | Парола        | Роля     |
|--------------------------|---------------|----------|
| admin@bank.bg            | admin123      | ADMIN    |
| employee@bank.bg         | employee123   | EMPLOYEE |
| ivan.petrov@mail.bg      | client123     | CLIENT   |
| office@techcorp.bg       | client456     | CLIENT   |

---

## Примерни заявки

### Логин
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "admin@bank.bg",
  "password": "admin123"
}
```

### Създаване на клиент (INDIVIDUAL)
```http
POST /api/clients
Authorization: Bearer <token>
Content-Type: application/json

{
  "clientType": "INDIVIDUAL",
  "firstName": "Мария",
  "lastName": "Стоянова",
  "egn": "9505051234",
  "email": "maria@example.bg",
  "phone": "0888555666",
  "address": "Варна, ул. Море 5"
}
```

### Създаване на сметка
```http
POST /api/accounts
Authorization: Bearer <token>
Content-Type: application/json

{
  "clientId": 1,
  "initialBalance": 500.00
}
```

### Отпускане на кредит
```http
POST /api/loans
Authorization: Bearer <token>
Content-Type: application/json

{
  "clientId": 1,
  "loanProductId": 1,
  "amount": 10000.00,
  "termMonths": 24
}
```

### Плащане на вноска
```http
PATCH /api/installments/1/pay
Authorization: Bearer <token>
```

---

## Роли и права

| Действие                        | ADMIN | EMPLOYEE | CLIENT |
|---------------------------------|:-----:|:--------:|:------:|
| Регистрация/Логин               | ✓     | ✓        | -      |
| Управление на клиенти           | ✓     | ✓        | ✗      |
| Управление на сметки            | ✓     | ✓        | ✗      |
| Отпускане на кредити            | ✓     | ✓        | ✗      |
| Преглед на всички данни         | ✓     | ✓        | ✗      |
| Собствен профил (/api/me/)      | -     | -        | ✓      |
| Собствени сметки                | -     | -        | ✓      |
| Собствени кредити               | -     | -        | ✓      |

---

## Изпълнени изисквания

- [x] JWT автентикация (register / login)
- [x] Три роли: ADMIN, EMPLOYEE, CLIENT
- [x] Клиенти: INDIVIDUAL и COMPANY с валидации (EGN, EIK)
- [x] Автоматично създаване на CLIENT потребител
- [x] Банкови сметки с автоматичен IBAN
- [x] Loan Products (CONSUMER, MORTGAGE) с seed данни
- [x] Кредити с бизнес правила (maxAmount, maxTermMonths)
- [x] Анюитетен погасителен план
- [x] PAID_OFF статус при изплащане на всички вноски
- [x] @Transactional при кредит + план
- [x] DTO pattern (без директно връщане на entity)
- [x] GlobalExceptionHandler с 5 персонализирани изключения
- [x] CORS за http://localhost:5173
- [x] Swagger / OpenAPI документация
- [x] Flyway миграции
- [x] Seed данни при стартиране
- [x] Unit тестове (ClientService, AccountService, LoanService, RepaymentService, JwtService)
- [x] Integration тестове (Auth, Loan + repayment plan)
- [x] BigDecimal за всички парични стойности

---

## Екипен принос

| Член | Отговорности |
|------|-------------|
|      |             |
|      |             |
|      |             |

*(Попълни с имената на членовете на екипа и техния принос)*
