package dev.rest.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// orders 테이블과 매핑
@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId; // 주문한 상품 ID
    private Long userId; // 주문한 사용자 ID
    private Integer quantity; // 주문 수량

    // 주문 완료 상태(고정)
    private String status = "ORDERED";
}
