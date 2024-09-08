DROP TABLE IF EXISTS addresses;
DROP TABLE IF EXISTS point_history;
DROP TABLE IF EXISTS product_category;
DROP TABLE IF EXISTS category;
DROP TABLE IF EXISTS ordered_items;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS users;

CREATE TABLE `users`
(
    `user_id`         varchar(50) PRIMARY KEY COMMENT '아이디',
    `user_name`       varchar(50)  NOT NULL COMMENT '이름',
    `user_password`   varchar(200) NOT NULL,
    `user_birth`      varchar(8)   NOT NULL COMMENT '생년월일 : 19840503',
    `user_auth`       varchar(10)  NOT NULL COMMENT '권한: ROLE_ADMIN, ROLE_USER',
    `user_point`      int          NOT NULL COMMENT '기본 100만 포인트 제공',
    `created_at`      datetime     NOT NULL COMMENT '가입 일자',
    `latest_login_at` datetime     NULL COMMENT '마지막 로그인 일자'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '회원';

CREATE TABLE addresses
(
    `address_id`     int AUTO_INCREMENT COMMENT '주소 ID',
    `user_id`        varchar(50)  NOT NULL COMMENT '사용자 id',
    `address`        varchar(100) NOT NULL COMMENT '실주소명',
    `address_detail` varchar(50)  NULL COMMENT '상세 주소명',
    PRIMARY KEY (`address_id`, `user_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '주소';

CREATE TABLE products
(
    `product_id`    int PRIMARY KEY AUTO_INCREMENT,
    `price`         int                 NOT NULL COMMENT '상품 가격',
    `name`          varchar(100) UNIQUE NOT NULL COMMENT '상품명',
    `description`   varchar(1000)       NULL COMMENT '상품 설명',
    `thumbnail_img` varchar(100) COMMENT '썸네일 이미지 -> 파일명',
    `detail_img`    varchar(100)        NOT NULL COMMENT '상세 이미지 -> 파일명'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '상품';

CREATE TABLE `product_category`
(
    `product_id`  int COMMENT '상품 id',
    `category_id` int COMMENT '상품이 속한 카테고리 id',
    PRIMARY KEY (`product_id`, `category_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '상품-카테고리 mapping';

CREATE TABLE `category`
(
    `category_id`   int PRIMARY KEY AUTO_INCREMENT,
    `category_name` varchar(20) UNIQUE NOT NULL COMMENT '카테고리명'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '카테고리';

-- 배송 주소 정보는 사용자가 주소를 삭제해도 유지됨 고려
CREATE TABLE orders
(
    `order_id`       int PRIMARY KEY AUTO_INCREMENT,
    `user_id`        varchar(50)  NOT NULL COMMENT '주문한 사용자의 ID',
    `order_date`     datetime     NOT NULL COMMENT '주문일자',
    `total_amount`   int          NOT NULL COMMENT '주문 상품의 총 가격',
    `address`        varchar(100) NOT NULL COMMENT '배송 주소',
    `address_detail` varchar(50)  NULL COMMENT '배송 상세 주소'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '사용자 주문';

CREATE TABLE ordered_items
(
    `order_id`        int COMMENT '주문 ID',
    `ordered_item_id` int COMMENT '주문 상품의 ID',
    `quantity`        int NOT NULL COMMENT '주문 상품 수량',
    `price`           int NOT NULL COMMENT '주문 당시의 상품 가격',
    PRIMARY KEY (`order_id`, `ordered_item_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '주문 명세';

CREATE TABLE `point_history`
(
    `history_id`  int PRIMARY KEY AUTO_INCREMENT,
    `user_id`     varchar(50) NOT NULL,
    `amount`      int         NOT NULL COMMENT '포인트 기록 금액',
    `description` varchar(5)  NOT NULL COMMENT '적립 or 사용',
    `record_date` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '내역 기록 일자'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '포인트 내역';

# 상품과 사용자는 삭제될 수 있음 고려

ALTER TABLE addresses
    ADD FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE;

ALTER TABLE `product_category`
    ADD FOREIGN KEY (`product_id`) REFERENCES products (`product_id`) ON DELETE CASCADE;

ALTER TABLE `product_category`
    ADD FOREIGN KEY (`category_id`) REFERENCES `category` (`category_id`) ON DELETE CASCADE;

ALTER TABLE orders
    ADD FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE;
ALTER TABLE orders;

ALTER TABLE ordered_items
    ADD FOREIGN KEY (`order_id`) REFERENCES orders (`order_id`) ON DELETE CASCADE;

ALTER TABLE ordered_items
    ADD FOREIGN KEY (`ordered_item_id`) REFERENCES products (`product_id`) ON DELETE CASCADE;

ALTER TABLE `point_history`
    ADD FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`);
