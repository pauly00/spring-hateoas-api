package dev.rest.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// 상품 등록/수정
@Valid // Bean Validation 적용
public record ProductRequest( // record: 불변 객체

    @NotBlank(message = "상품명을 적어주세요.")
    String name,

    @Size(max = 1000, message = "설명은 1000자 미만으로 작성하세요.")
    String description,

    @Min(value = 0, message = "가격은 0원 이상이어야 합니다.")
    Integer price,

    @Min(value = 1, message = "재고는 최소 1개 이상이어야 합니다.")
    Integer stock,

    @NotBlank(message = "카테고리는 필수입니다.")
    String category

) {}
