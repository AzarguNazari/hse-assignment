package com.hse.product.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "CategoryRequest", description = "Payload used to create or update a category.")
public record CategoryRequest(
        @Schema(description = "Category name, unique among its siblings", example = "Laptops", maxLength = 120, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Category name is required")
        @Size(max = 120, message = "Category name must be at most 120 characters")
        String name,

        @Schema(description = "Optional category description", example = "Portable computers and accessories", maxLength = 1000)
        @Size(max = 1000, message = "Description must be at most 1000 characters")
        String description,

        @Schema(description = "Identifier of the parent category; omit for a root category", example = "2", nullable = true)
        Long parentId
) {
}
