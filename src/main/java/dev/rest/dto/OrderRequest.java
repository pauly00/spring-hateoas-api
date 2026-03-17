package dev.rest.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// 주문 요청
public record OrderRequest(

    @NotNull(message = "상품 ID는 필수입니다.")
    Long productId, // 주문할 상품 ID

    @Min(value = 1, message = "수량은 최소 1개 이상이어야 합니다.")
    Integer quantity // 주문 수량

) {}
