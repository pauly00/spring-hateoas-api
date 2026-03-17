package dev.rest.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// products 테이블과 매핑
@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // 자동생성
    private Long id;

    private String name; // 상품이름
    private String description; // 상품 설명
    private Integer price; // 가격 (0원 이상)
    private Integer stock; // 재고 수량
    private String category; // 카테고리 (예: 노트북, 스마트폰)
    private Long userId; // 상품을 등록한 사용자 ID (외래키)
}
