# Spring HATEOAS Market API

Spring Boot 기반의 중고 전자기기 마켓 REST API입니다.
HATEOAS를 적용하여 응답에 `_links`를 포함하고, 클라이언트가 다음 가능한 행동을 응답에서 직접 확인할 수 있습니다.

---

## Tech Stack

- Java 17
- Spring Boot 4.0.3
- Spring Data JPA
- Spring HATEOAS
- Spring Security
- Spring Validation
- MySQL
- Springdoc OpenAPI (Swagger UI)

---

## HATEOAS 개념

일반 REST API는 응답에 데이터만 반환합니다.
HATEOAS는 데이터와 함께 **다음에 수행 가능한 행동의 URL**을 `_links`로 함께 반환합니다.

```json
{
  "id": 1,
  "name": "맥북 프로 16인치 M3",
  "_links": {
    "self":           { "href": "GET /api/products/1" },
    "update-product": { "href": "PUT /api/products/1" },
    "delete-product": { "href": "DELETE /api/products/1" },
    "order":          { "href": "POST /api/orders" }
  }
}
```

| `_links` 항목 | 포함 조건 |
|--------------|-----------|
| `update-product`, `delete-product` | 본인 소유 상품일 때만 |
| `order` | 재고(stock) > 0 일 때만 |

---

## 비즈니스 로직

```
users (사용자)
  └── products (상품 등록/수정/삭제)
        └── orders (주문 → 재고 자동 차감)
```

1. 사용자가 로그인/회원가입한다
2. 상품을 등록한다 (같은 사용자가 동일한 상품명 중복 등록 불가)
3. 다른 사용자가 상품을 조회하고 주문한다
4. 주문이 생성되면 해당 상품의 재고가 자동 차감된다
5. 재고가 0이 되면 응답의 `order` 링크가 제거된다

> **인증 미구현**: 현재 모든 요청의 userId는 `1L`(kim_dev)로 고정됩니다. JWT는 추후 구현 예정입니다.

---

## 프로젝트 구조

```
src/main/java/dev/rest/
├── config/
│   ├── DataInitializer.java        초기 유저 비밀번호 BCrypt 변환 (앱 시작 시 1회)
│   ├── GlobalExceptionHandler.java 전역 예외 처리 (4xx/5xx 상태코드 분기)
│   ├── OpenApiConfig.java          Swagger UI 상단 정보 설정
│   └── SecurityConfig.java         Spring Security 설정 + BCryptPasswordEncoder 빈
├── controller/
│   ├── AuthController.java         POST /api/auth/login, /signup
│   ├── AuthResponse.java           인증 응답 DTO
│   ├── OrderController.java        POST /api/orders, GET /api/orders/{id}
│   ├── OrderResponse.java          주문 응답 DTO
│   ├── ProductController.java      상품 CRUD API
│   └── ProductResponse.java        상품 응답 DTO
├── dto/
│   ├── LoginRequest.java           로그인 요청 DTO
│   ├── OrderRequest.java           주문 요청 DTO
│   ├── ProductRequest.java         상품 요청 DTO
│   └── SignupRequest.java          회원가입 요청 DTO
├── entity/
│   ├── Order.java                  주문 JPA 엔티티
│   ├── Product.java                상품 JPA 엔티티
│   └── User.java                   사용자 JPA 엔티티
├── repository/
│   ├── OrderRepository.java
│   ├── ProductRepository.java
│   └── UserRepository.java
└── service/
    ├── AuthService.java            로그인/회원가입 비즈니스 로직
    ├── OrderService.java           주문 비즈니스 로직 + 재고 차감
    └── ProductService.java         상품 비즈니스 로직 + 권한/중복 체크
```

---

## 실행 방법

### 1. DB 초기화 (최초 1회, MySQL에서 직접 실행)

```
src/main/resources/schema.sql  → 테이블 생성
src/main/resources/data.sql    → 초기 데이터 삽입
```

앱 실행 시 `hateoas_market_db`가 없으면 자동 생성됩니다 (`createDatabaseIfNotExist=true`).

### 2. 앱 실행

```bash
./gradlew bootRun
```

앱이 시작되면 `DataInitializer`가 초기 3명의 placeholder 비밀번호를 BCrypt 해시로 자동 교체합니다.

### 3. Swagger UI

```
http://localhost:8080/swagger-ui/index.html
```

---

## 초기 데이터

### users

| id | username  | password | email         |
|----|-----------|----------|---------------|
| 1  | kim_dev   | kim1234  | kim@fisa.com  |
| 2  | lee_code  | lee1234  | lee@fisa.com  |
| 3  | park_tech | park1234 | park@fisa.com |

> 비밀번호는 DB에 BCrypt 해시로 저장됩니다. 위 값은 로그인 시 입력값입니다.

### products (초기 11개)

| id | 상품명 | 소유자 |
|----|--------|--------|
| 1  | 맥북 프로 16인치 M3 | **kim_dev (1)** |
| 2  | LG 그램 17인치 | lee_code (2) |
| 3  | 삼성 갤럭시 북3 Pro | park_tech (3) |
| 4  | 아이폰 15 Pro 256GB | **kim_dev (1)** |
| 5  | 갤럭시 S24 Ultra | lee_code (2) |
| 6  | 에어팟 프로 2세대 | park_tech (3) |
| 7  | 소니 WH-1000XM5 | **kim_dev (1)** |
| 8  | 아이패드 프로 11인치 M2 | lee_code (2) |
| 9  | 갤럭시 탭 S9 | park_tech (3) |
| 10 | 로지텍 MX Keys 키보드 | **kim_dev (1)** |
| 11 | LG 27인치 4K 모니터 | lee_code (2) |

> userId가 1로 고정이므로 수정/삭제는 **id 1, 4, 7, 10** 만 가능합니다.

---

## API 목록

### Auth

| Method | URL | 설명 |
|--------|-----|------|
| POST | /api/auth/login | 로그인 |
| POST | /api/auth/signup | 회원가입 |

### Product

| Method | URL | 설명 |
|--------|-----|------|
| POST | /api/products | 상품 등록 |
| GET | /api/products | 상품 목록 조회 (카테고리 필터, 페이징) |
| GET | /api/products/{id} | 상품 상세 조회 |
| PUT | /api/products/{id} | 상품 수정 (본인 소유만) |
| DELETE | /api/products/{id} | 상품 삭제 (본인 소유만) |

### Order

| Method | URL | 설명 |
|--------|-----|------|
| POST | /api/orders | 주문 생성 (재고 자동 차감) |
| GET | /api/orders/{orderId} | 주문 조회 (본인 주문만) |

---

## 에러 응답 형식

모든 에러는 `GlobalExceptionHandler`에서 처리되어 아래 형식으로 반환됩니다.

```json
{
  "timestamp": "2026-03-18T10:00:00",
  "status": 403,
  "error": "Forbidden",
  "message": "본인 소유 상품이 아니라 수정할 수 없습니다 (상품 id=2)"
}
```

| 상태코드 | 발생 상황 |
|---------|---------|
| 400 | 재고 부족 |
| 401 | 비밀번호 불일치 |
| 403 | 다른 사람 상품 수정/삭제, 다른 사람 주문 조회 |
| 404 | 존재하지 않는 상품/주문 |
| 409 | 아이디/이메일 중복, 동일 상품명 중복 등록 |

---

## Swagger UI 테스트 가이드

### 1. POST /api/auth/login — 로그인

```json
{ "username": "kim_dev", "password": "kim1234" }
```

응답 `200` — `_links`에 products 목록 링크 포함

---

### 2. POST /api/auth/signup — 회원가입

```json
{ "username": "new_user", "password": "pass1234", "email": "new@fisa.com" }
```

응답 `201` — `_links`에 login 링크 포함

---

### 3. POST /api/products — 상품 등록

```json
{
  "name": "갤럭시 북4 Pro",
  "description": "구매 6개월, 상태 최상",
  "price": 1200000,
  "stock": 2,
  "category": "노트북"
}
```

응답 `201` — 동일 사용자가 같은 상품명 재등록 시 `409` 반환

---

### 4. GET /api/products — 상품 목록 조회

| 파라미터 | 설명 | 예시 |
|---------|------|------|
| category | 카테고리 필터 (선택) | 노트북 |
| page | 페이지 번호 (0부터) | 0 |
| size | 페이지당 개수 | 5 |
| sort | **반드시 비워두기** | |

응답 `200` — 다음 페이지 있으면 `next`, 이전 페이지 있으면 `prev` 링크 포함

---

### 5. GET /api/products/{id} — 상품 상세 조회

id에 `1~11` 입력

| 응답 `_links` | 포함 조건 |
|--------------|-----------|
| update-product, delete-product | id가 1, 4, 7, 10일 때 (kim_dev 소유) |
| order | 재고 > 0 일 때 |

---

### 6. PUT /api/products/{id} — 상품 수정

| 사용자 | 수정 가능 id |
|--------|-------------|
| kim_dev (현재 고정) | **1, 4, 7, 10** |
| lee_code | 2, 5, 8, 11 |
| park_tech | 3, 6, 9 |

다른 사람 상품 요청 시 → `403 본인 소유 상품이 아니라 수정할 수 없습니다`

응답 `200`

---

### 7. DELETE /api/products/{id} — 상품 삭제

수정과 동일한 소유자 규칙 적용. 다른 사람 상품 요청 시 → `403`

응답 `204` (응답 바디 없음)

---

### 8. POST /api/orders — 주문 생성

```json
{ "productId": 2, "quantity": 1 }
```

응답 `201` — 해당 상품 재고 자동 차감

| 실패 케이스 | 응답 |
|------------|------|
| 존재하지 않는 productId | `404` |
| quantity > 재고 | `400 재고 부족 (현재 재고=N, 요청 수량=M)` |

---

### 9. GET /api/orders/{orderId} — 주문 조회

주문 생성 후 응답의 `_links.self`에서 orderId 확인 후 입력

다른 사람 주문 조회 시 → `403 본인 주문이 아니라 조회할 수 없습니다`

---

## 알려진 제한 사항

| 항목 | 내용 |
|------|------|
| 인증 | userId 하드코딩 (`1L`, kim_dev), JWT 미구현 |
| 동시성 | 재고 차감 시 동시 주문에 대한 처리 없음 |
| 상품 중복 기준 | 동일 사용자의 동일 상품명 — `UNIQUE(name, user_id)` |

---

## DB 중복 데이터 정리 (기존 DB 사용 시)

앱 재시작마다 상품이 중복 삽입된 경우 아래 쿼리로 정리합니다.

```sql
-- 1. 주문 먼저 삭제 (FK 제약)
DELETE FROM orders;

-- 2. 중복 상품 제거: (name, user_id) 기준 가장 낮은 id만 남김
DELETE p1 FROM products p1
INNER JOIN products p2
  ON p1.name = p2.name AND p1.user_id = p2.user_id AND p1.id > p2.id;

-- 3. UNIQUE 제약 추가 (없는 경우)
ALTER TABLE products ADD CONSTRAINT uq_product_name_user UNIQUE (name, user_id);
```
