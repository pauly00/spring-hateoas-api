package dev.rest.controller;

import dev.rest.dto.ProductRequest;
import dev.rest.entity.Product;
import dev.rest.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.Link;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Tag(name = "Product", description = "상품 등록/조회/수정/삭제")
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Long id) {
            return id;
        }
        return 1L; // 토큰 미제공 시 기본값 (테스트용)
    }

    /**
     * POST /api/products - 상품 등록
     * @Valid → ProductRequest Bean Validation 실행 (실패 시 400 반환)
     * EntityModel.of() → 응답 객체에 _links 필드 추가 (HATEOAS)
     * linkTo(methodOn(...)) → 메서드 기반으로 URL 자동 생성
     */
    @Operation(summary = "상품 등록", description = "name, description, price, stock, category 입력")
    @PostMapping
    public ResponseEntity<EntityModel<ProductResponse>> createProduct(
            @Valid @RequestBody ProductRequest request) {

        Long userId = getCurrentUserId();

        // 저장
        Product savedProduct = productService.save(request, userId);
        Long id = savedProduct.getId();

        // Entity → Response DTO
        ProductResponse response = new ProductResponse(
                savedProduct.getId(),
                savedProduct.getName(),
                savedProduct.getDescription(),
                savedProduct.getPrice(),
                savedProduct.getStock(),
                savedProduct.getCategory(),
                savedProduct.getUserId()
        );

        // HATEOAS 링크 추가
        EntityModel<ProductResponse> entityModel = EntityModel.of(response);
        entityModel.add(linkTo(methodOn(ProductController.class).getProduct(id)).withSelfRel());
        entityModel.add(Link.of("/swagger-ui/index.html").withRel("profile"));
        entityModel.add(linkTo(methodOn(ProductController.class).getAllProducts(null, null)).withRel("list-products"));
        entityModel.add(linkTo(methodOn(ProductController.class).updateProduct(id, null)).withRel("update-product"));
        entityModel.add(linkTo(methodOn(ProductController.class).deleteProduct(id)).withRel("delete-product"));

        // 201 Created + Location 헤더 자동 설정
        return ResponseEntity.created(entityModel.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(entityModel);
    }

    /**
     * GET /api/products/{id} - 상품 상세 조회
     *
     * TODO:
     *  1. productService.findById(id) 로 상품 조회
     *  2. ProductResponse 변환 후 EntityModel 생성
     *  3. 링크 추가: self, profile 항상 포함
     *  4. 인증된 사용자 && 내 상품 → update-product, delete-product 링크 추가
     *  5. 인증된 사용자 && 재고 > 0  → order 링크 추가 (/api/orders, POST)
     *  6. 200 OK 반환
     */
    @Operation(summary = "상품 상세 조회", description = "id 입력, 본인 소유 상품이면 수정/삭제 링크, 재고 있으면 주문 링크 포함")
    @GetMapping("/{id}")
    public ResponseEntity<?> getProduct(@PathVariable Long id) {
        Long userId = getCurrentUserId();

        Product product = productService.findById(id); // 상품 조회

        // Entity → Response DTO
        ProductResponse response = new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getCategory(),
                product.getUserId()
        );

        // HATEOAS 링크 추가
        EntityModel<ProductResponse> entityModel = EntityModel.of(response);
        entityModel.add(linkTo(methodOn(ProductController.class).getProduct(id)).withSelfRel()); // 자기 자신 링크
        entityModel.add(Link.of("/swagger-ui/index.html").withRel("profile")); // API 명세 링크

        // 내 상품인 경우 수정/삭제 링크 추가
        if (product.getUserId().equals(userId)) {
            entityModel.add(linkTo(methodOn(ProductController.class).updateProduct(id, null)).withRel("update-product"));
            entityModel.add(linkTo(methodOn(ProductController.class).deleteProduct(id)).withRel("delete-product"));
        }

        // 재고 있는 경우 주문 링크 추가
        if (product.getStock() > 0) {
            entityModel.add(Link.of("/api/orders").withRel("order")); // 주문 생성 링크
        }

        return ResponseEntity.ok(entityModel); // 200 OK 반환
    }

    /**
     * GET /api/products - 전체 상품 목록 조회 (필터링 + 페이징)
     *
     * TODO:
     *  1. category 있으면 productService.findByCategory(category, pageable)
     *     없으면 productService.findAll(pageable)
     *  2. 각 상품을 ProductResponse로 변환 후 리스트 구성
     *  3. 링크 추가: self, profile, next(다음 페이지), prev(이전 페이지)
     *  4. page.hasNext() / page.hasPrevious() 로 링크 조건 분기
     *  5. 200 OK 반환
     */
    @Operation(summary = "상품 목록 조회", description = "category 필터 선택, page/size 입력, sort는 null로 설정")
    @GetMapping
    public ResponseEntity<?> getAllProducts(
            @RequestParam(required = false) String category,
            Pageable pageable) {
        Page<Product> products = productService.findAll(category, pageable); // 상품 목록 페이징 조회

        // 각 상품을 EntityModel로 변환
        List<EntityModel<ProductResponse>> productModels = products.getContent().stream()
                .map(product -> {
                    ProductResponse response = new ProductResponse(
                            product.getId(),
                            product.getName(),
                            product.getDescription(),
                            product.getPrice(),
                            product.getStock(),
                            product.getCategory(),
                            product.getUserId()
                    );
                    EntityModel<ProductResponse> model = EntityModel.of(response);
                    model.add(linkTo(methodOn(ProductController.class).getProduct(product.getId())).withSelfRel()); // 개별 상품 링크
                    return model;
                })
                .toList();

        // CollectionModel로 묶기
        CollectionModel<EntityModel<ProductResponse>> collectionModel = CollectionModel.of(productModels);
        collectionModel.add(linkTo(methodOn(ProductController.class).getAllProducts(category, pageable)).withSelfRel()); // 자기 자신 링크
        collectionModel.add(Link.of("/swagger-ui/index.html").withRel("profile")); // API 명세 링크

        // 다음/이전 페이지 링크 조건부 추가
        int currentPage = products.getNumber();
        int pageSize = products.getSize();
        String categoryParam = (category != null && !category.isBlank()) ? "&category=" + category : "";

        if (products.hasNext()) {
            collectionModel.add(Link.of("/api/products?page=" + (currentPage + 1) + "&size=" + pageSize + categoryParam).withRel("next")); // 다음 페이지 링크
        }
        if (products.hasPrevious()) {
            collectionModel.add(Link.of("/api/products?page=" + (currentPage - 1) + "&size=" + pageSize + categoryParam).withRel("prev")); // 이전 페이지 링크
        }

        return ResponseEntity.ok(collectionModel); // 200 OK 반환
    }

    /**
     * PUT /api/products/{id} - 상품 수정
     *
     * TODO:
     *  1. productService.update(id, request, userId) 호출
     *     - 내부에서 userId 불일치 시 403 예외
     *  2. 수정된 결과를 ProductResponse로 변환
     *  3. 링크 추가: self(GET), profile, list-products, delete-product
     *  4. 200 OK 반환
     */
    @Operation(summary = "상품 수정", description = "본인 소유 상품만 수정 가능 · user1(kim_dev): id 1,4,7,10 · user2(lee_code): id 2,5,8,11 · user3(park_tech): id 3,6,9")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(
            @PathVariable Long id,
            @RequestBody ProductRequest request) {
        Long userId = getCurrentUserId();

        Product updatedProduct = productService.update(id, request, userId); // 상품 수정

        // Entity → Response DTO
        ProductResponse response = new ProductResponse(
                updatedProduct.getId(),
                updatedProduct.getName(),
                updatedProduct.getDescription(),
                updatedProduct.getPrice(),
                updatedProduct.getStock(),
                updatedProduct.getCategory(),
                updatedProduct.getUserId()
        );

        // HATEOAS 링크 추가
        EntityModel<ProductResponse> entityModel = EntityModel.of(response);
        entityModel.add(linkTo(methodOn(ProductController.class).getProduct(id)).withSelfRel()); // 상품 상세 링크
        entityModel.add(Link.of("/swagger-ui/index.html").withRel("profile")); // API 명세 링크
        entityModel.add(linkTo(methodOn(ProductController.class).getAllProducts(null, null)).withRel("list-products")); // 목록 링크
        entityModel.add(linkTo(methodOn(ProductController.class).deleteProduct(id)).withRel("delete-product")); // 삭제 링크

        return ResponseEntity.ok(entityModel); // 200 OK 반환
    }

    /**
     * DELETE /api/products/{id} - 상품 삭제
     *
     * TODO:
     *  1. productService.delete(id, userId) 호출
     *     - 내부에서 userId 불일치 시 403 예외
     *  2. 삭제된 상품 정보로 ProductResponse 구성
     *  3. 링크 추가: self, profile, list-products
     *  4. 204 No Content 반환 (ResponseEntity.noContent().build())
     */
    @Operation(summary = "상품 삭제", description = "본인 소유 상품만 삭제 가능 · user1(kim_dev): id 1,4,7,10 · user2(lee_code): id 2,5,8,11 · user3(park_tech): id 3,6,9 · 성공 시 204 반환")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        Long userId = getCurrentUserId();

        productService.delete(id, userId); // 상품 삭제

        return ResponseEntity.noContent().build(); // 204 No Content 반환
    }
}
