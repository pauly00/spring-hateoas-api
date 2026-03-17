package dev.rest.service;

import dev.rest.dto.ProductRequest;
import dev.rest.entity.Product;
import dev.rest.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public Product save(ProductRequest request, Long userId) {
        Product product = new Product();
        product.setName(request.name());           // 상품명 설정
        product.setDescription(request.description()); // 상세 설명 설정
        product.setPrice(request.price());         // 가격 설정
        product.setStock(request.stock());         // 재고 설정
        product.setCategory(request.category());   // 카테고리 설정
        product.setUserId(userId);                 // 등록자 ID 설정
        return productRepository.save(product);    // DB 저장 및 결과 반환
    }

    public Product findById(Long id) {
        return productRepository.findById(id)      // ID로 상품 조회
                .orElseThrow(() -> new RuntimeException("404 Not Found: 상품 " + id)); // 미존재 시 404 예외 발생
    }

    public Page<Product> findAll(String category, Pageable pageable) {
        if (category != null && !category.isBlank()) {
            return productRepository.findByCategory(category, pageable); // 카테고리별 페이징 조회
        }
        return productRepository.findAll(pageable); // 전체 페이징 조회
    }

    public Product update(Long id, ProductRequest request, Long userId) {
        Product product = findById(id); // 수정할 상품 조회

        if (!product.getUserId().equals(userId)) {
            throw new RuntimeException("403 Forbidden: 수정 권한 없음"); // 작성자 불일치 시 403 예외 발생
        }

        product.setName(request.name());           // 상품명 갱신
        product.setDescription(request.description()); // 설명 갱신
        product.setPrice(request.price());         // 가격 갱신
        product.setStock(request.stock());         // 재고 갱신
        product.setCategory(request.category());   // 카테고리 갱신
        return productRepository.save(product);    // 변경 내용 저장
    }

    public Product delete(Long id, Long userId) {
        Product product = findById(id); // 삭제할 상품 조회

        if (!product.getUserId().equals(userId)) {
            throw new RuntimeException("403 Forbidden: 삭제 권한 없음"); // 작성자 불일치 시 403 예외 발생
        }

        productRepository.delete(product); // DB에서 삭제
        return product; // 삭제된 데이터 반환
    }
}