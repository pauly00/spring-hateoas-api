package dev.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// 주문 요청
public record OrderRequest(

    @NotNull
    @Schema(description = "주문할 상품 ID (1~11)", example = "1")
    Long productId,

    @Min(1)
    @Schema(description = "주문 수량 (재고 이하로 입력)", example = "1")
    Integer quantity

) {}
