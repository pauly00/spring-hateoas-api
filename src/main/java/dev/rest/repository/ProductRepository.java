package dev.rest.repository;

import dev.rest.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

// JpaRepository<엔티티, PK타입> 상속만으로 기본 CRUD 자동 제공
// (save, findById, findAll, delete 등)
public interface ProductRepository extends JpaRepository<Product, Long> {

    // SELECT * FROM products WHERE category = ? + 페이징
    // 메서드명 규칙(findBy + 필드명)으로 Spring Data JPA가 쿼리 자동 생성
    Page<Product> findByCategory(String category, Pageable pageable);

    boolean existsByNameAndUserId(String name, Long userId);
}
