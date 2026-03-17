-- =============================================
-- IT 기기 & 전자제품 중고 마켓 - DDL
-- =============================================

-- HATEOAS 기반 REST API 실습용 데이터베이스
-- (Hypermedia As The Engine Of Application State)
-- 상품 등록/조회/수정/삭제 + 주문 기능을 _links로 연결
DROP DATABASE IF EXISTS hateoas_market_db;
CREATE DATABASE IF NOT EXISTS hateoas_market_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE hateoas_market_db;

CREATE TABLE IF NOT EXISTS users (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50)  NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email    VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS products (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100)   NOT NULL,
    description VARCHAR(1000),
    price       INT            NOT NULL,
    stock       INT            NOT NULL,
    category    VARCHAR(50)    NOT NULL,
    user_id     BIGINT         NOT NULL,
    CONSTRAINT fk_product_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS orders (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT       NOT NULL,
    user_id    BIGINT       NOT NULL,
    quantity   INT          NOT NULL,
    status     VARCHAR(20)  NOT NULL DEFAULT 'ORDERED',
    CONSTRAINT fk_order_product FOREIGN KEY (product_id) REFERENCES products(id),
    CONSTRAINT fk_order_user    FOREIGN KEY (user_id)    REFERENCES users(id)
);
