package dev.rest.controller;

import lombok.AllArgsConstructor;
import lombok.Getter;

// 주문 응답 DTO
// EntityModel.of(OrderResponse) 로 감싸면 JSON에 _links 필드가 자동 추가됨
@Getter
@AllArgsConstructor
public class OrderResponse {
    private Long id;        // 주문 고유 ID
    private Long productId; // 주문한 상품 ID
    private Integer quantity; // 주문 수량
    private String status;  // 주문 상태
}
