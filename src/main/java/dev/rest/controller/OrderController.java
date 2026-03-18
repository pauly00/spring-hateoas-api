package dev.rest.controller;

import dev.rest.dto.OrderRequest;
import dev.rest.entity.Order;
import dev.rest.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.Link;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Tag(name = "Order", description = "주문 생성/조회")
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Long id) {
            return id;
        }
        return 1L; // 토큰 미제공 시 기본값 (테스트용)
    }

    @Operation(summary = "주문 생성", description = "productId(1~11)와 quantity(재고 이하) 입력, 성공 시 재고 자동 차감")
    @PostMapping
    public ResponseEntity<EntityModel<?>> createOrder(@Valid @RequestBody OrderRequest request) {
        Long userId = getCurrentUserId();

        Order savedOrder = orderService.order(request, userId); // 주문 로직 실행
        Long orderId = savedOrder.getId(); // 생성된 주문 ID 추출

        OrderResponse response = new OrderResponse(
                savedOrder.getId(),
                savedOrder.getProductId(),
                savedOrder.getQuantity(),
                savedOrder.getStatus()
        ); // 응답용 DTO 생성ㅇ

        EntityModel<OrderResponse> entityModel = EntityModel.of(response);
        entityModel.add(linkTo(methodOn(OrderController.class).getOrder(orderId)).withSelfRel()); // self 링크 추가
        entityModel.add(Link.of("/swagger-ui/index.html").withRel("profile")); // API 명세 링크 추가
        entityModel.add(linkTo(methodOn(ProductController.class).getProduct(savedOrder.getProductId())).withRel("product")); // 상품 상세 링크 추가
        entityModel.add(linkTo(methodOn(ProductController.class).getAllProducts(null, null)).withRel("list-products")); // 전체 목록 링크 추가

        return ResponseEntity
                .created(entityModel.getRequiredLink(IanaLinkRelations.SELF).toUri()) // 201 상태코드 및 Location 헤더 설정
                .body(entityModel); // 응답 반환
    }

    @Operation(summary = "주문 조회", description = "주문 생성 후 발급된 orderId 입력, 본인 주문만 조회 가능")
    @GetMapping("/{orderId}")
    public ResponseEntity<EntityModel<?>> getOrder(@PathVariable Long orderId) {
        Long userId = getCurrentUserId();

        Order order = orderService.findById(orderId, userId); // 주문 내역 조회

        OrderResponse response = new OrderResponse(
                order.getId(),
                order.getProductId(),
                order.getQuantity(),
                order.getStatus()
        ); // 응답용 DTO 생성

        EntityModel<OrderResponse> entityModel = EntityModel.of(response);
        entityModel.add(linkTo(methodOn(OrderController.class).getOrder(orderId)).withSelfRel()); // self 링크 추가
        entityModel.add(Link.of("/swagger-ui/index.html").withRel("profile")); // API 명세 링크 추가
        entityModel.add(linkTo(methodOn(ProductController.class).getProduct(order.getProductId())).withRel("product")); // 상품 상세 링크 추가
        entityModel.add(linkTo(methodOn(ProductController.class).getAllProducts(null, null)).withRel("list-products")); // 전체 목록 링크 추가

        return ResponseEntity.ok(entityModel); // 200 OK 응답 반환
    }
}