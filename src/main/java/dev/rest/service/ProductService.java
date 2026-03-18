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
        if (productRepository.existsByNameAndUserId(request.name(), userId)) {
            throw new RuntimeException("409 Conflict: 동일한 상품명이 이미 등록되어 있습니다 - " + request.name());
        }

        Product product = new Product();
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setCategory(request.category());
        product.setUserId(userId);
        return productRepository.save(product);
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
        Product product = findById(id);

        if (!product.getUserId().equals(userId)) {
            throw new RuntimeException("403 Forbidden: 본인 소유 상품이 아니라 수정할 수 없습니다 (상품 id=" + id + ")");
        }

        // 상품명이 변경됐고 동일한 이름이 이미 존재하면 거부
        if (!product.getName().equals(request.name()) &&
                productRepository.existsByNameAndUserId(request.name(), userId)) {
            throw new RuntimeException("409 Conflict: 동일한 상품명이 이미 등록되어 있습니다 - " + request.name());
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
            throw new RuntimeException("403 Forbidden: 본인 소유 상품이 아니라 삭제할 수 없습니다 (상품 id=" + id + ")");
        }

        productRepository.delete(product); // DB에서 삭제
        return product; // 삭제된 데이터 반환
    }
}