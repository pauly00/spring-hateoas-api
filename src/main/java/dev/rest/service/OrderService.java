package dev.rest.service;

import dev.rest.dto.OrderRequest;
import dev.rest.entity.Order;
import dev.rest.entity.Product;
import dev.rest.repository.OrderRepository;
import dev.rest.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

// 주문 관련 비즈니스 로직 처리
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    /**
     * 주문 생성
     *
     * TODO:
     *  1. productRepository.findById(request.productId()) 로 상품 조회
     *     - 없으면 RuntimeException → 404
     *  2. 재고 확인: product.getStock() < request.quantity()
     *     - 부족하면 RuntimeException → 400
     *  3. 재고 차감: product.setStock(재고 - 수량) → productRepository.save(product)
     *  4. Order 객체 생성 후 저장, 저장된 Order 반환
     */
    public Order order(OrderRequest request, Long userId) {
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new RuntimeException("404 Not Found: 상품 " + request.productId())); // 상품 미존재 시 404

        if (product.getStock() < request.quantity()) {
            throw new RuntimeException("400 Bad Request: 재고가 부족합니다 (현재 재고=" + product.getStock() + ", 요청 수량=" + request.quantity() + ")");
        }

        product.setStock(product.getStock() - request.quantity()); // 재고 차감
        productRepository.save(product);                           // 변경된 재고 저장

        Order order = new Order();
        order.setProductId(request.productId()); // 주문 상품 ID 설정
        order.setUserId(userId);                 // 주문자 ID 설정
        order.setQuantity(request.quantity());   // 주문 수량 설정
        return orderRepository.save(order);      // DB 저장 및 결과 반환
    }

    /**
     * 주문 단건 조회
     *
     * TODO:
     *  1. orderRepository.findById(orderId) 로 주문 조회
     *     - 없으면 RuntimeException → 404
     *  2. userId 비교: 내 주문이 아니면 RuntimeException → 403
     *  3. Order 반환
     */
    public Order findById(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("404 Not Found: 주문 " + orderId)); // 주문 미존재 시 404

        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("403 Forbidden: 본인 주문이 아니라 조회할 수 없습니다 (주문 id=" + orderId + ")");
        }

        return order; // 조회된 주문 반환
    }
}
