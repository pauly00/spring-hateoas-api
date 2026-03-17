package dev.rest.repository;

import dev.rest.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

// 기본 CRUD는 JpaRepository 상속으로 자동 제공
public interface OrderRepository extends JpaRepository<Order, Long> {

    // TODO: 필요 시 사용자별 주문 목록 조회 메서드 추가
    // List<Order> findByUserId(Long userId);
}
