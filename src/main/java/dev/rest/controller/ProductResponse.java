package dev.rest.controller;

import lombok.AllArgsConstructor;
import lombok.Getter;

// 상품 응답 DTO
// EntityModel.of(ProductResponse) 로 감싸면 JSON에 _links 필드가 자동 추가됨
@Getter
@AllArgsConstructor
public class ProductResponse {
    private Long id;            // 상품 고유 ID
    private String name;        // 상품명
    private String description; // 상품 설명
    private Integer price;      // 가격
    private Integer stock;      // 재고
    private String category;    // 카테고리
    private Long userId;        // 등록한 사용자 ID
}
