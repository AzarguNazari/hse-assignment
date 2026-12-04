package com.hse.product.api;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(name = "CategoryResponse", description = "A category, optionally including its nested child categories.")
public record CategoryResponse(
        Long id,
        String name,
        String description,
        Long parentId,
        long productCount,
        @ArraySchema(schema = @Schema(implementation = CategoryResponse.class))
        List<CategoryResponse> children
) {
}
