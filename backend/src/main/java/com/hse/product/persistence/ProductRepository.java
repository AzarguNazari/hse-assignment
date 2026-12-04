package com.hse.product.persistence;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<ProductEntity, Long> {

    List<ProductEntity> findAllByOrderByNameAsc();

    List<ProductEntity> findByCategoryIdOrderByNameAsc(Long categoryId);

    List<ProductEntity> findByCategoryIdInOrderByNameAsc(Collection<Long> categoryIds);

    long countByCategoryId(Long categoryId);

    boolean existsBySkuIgnoreCase(String sku);

    boolean existsBySkuIgnoreCaseAndIdNot(String sku, Long id);
}
