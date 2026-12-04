package com.hse.product.api;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;

@Builder
@Schema(name = "ProductResponse", description = "A product in the catalog.")
public record ProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Integer stock,
        String sku,
        String imageUrl,
        Long categoryId,
        String categoryName,
        String categoryPath,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
