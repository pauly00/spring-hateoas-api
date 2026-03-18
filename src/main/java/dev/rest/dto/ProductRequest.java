package dev.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// 상품 등록/수정
@Valid // Bean Validation 적용
public record ProductRequest( // record: 불변 객체

    @NotBlank
    @Schema(description = "상품명", example = "맥북 프로 16인치 M3")
    String name,

    @Size(max = 1000)
    @Schema(description = "상품 설명 (1000자 이내)", example = "2023년형 M3 Pro 칩 탑재. 스크래치 없는 상태 좋은 중고품.")
    String description,

    @Min(0)
    @Schema(description = "가격 (0원 이상)", example = "3200000")
    Integer price,

    @Min(1)
    @Schema(description = "재고 수량 (1개 이상)", example = "1")
    Integer stock,

    @NotBlank
    @Schema(description = "카테고리", example = "노트북")
    String category

) {}
