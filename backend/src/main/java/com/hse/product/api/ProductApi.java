package com.hse.product.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;

@RequestMapping("/api/products")
@Tag(name = "Products", description = "Browse, search and manage products in the catalog.")
public interface ProductApi {

    @GetMapping
    @Operation(
            summary = "List products",
            description = "Returns all products ordered by name. The result can be narrowed down by category, "
                    + "optionally including descendants of that category, and by a free-text search term."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Products returned successfully",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProductResponse.class)))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "The referenced category does not exist",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    List<ProductResponse> list(
            @Parameter(description = "Only return products that belong to this category", example = "3")
            @RequestParam(required = false) Long categoryId,
            @Parameter(description = "When a categoryId is supplied, also include products from its descendant categories", example = "true")
            @RequestParam(defaultValue = "false") boolean includeDescendants,
            @Parameter(description = "Case-insensitive search across product name, description and SKU", example = "laptop")
            @RequestParam(required = false) String search
    );

    @GetMapping("/{id}")
    @Operation(summary = "Get a product by id", description = "Returns a single product, including its category path.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Product found",
                    content = @Content(schema = @Schema(implementation = ProductResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No product exists with the given id",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    ProductResponse get(
            @Parameter(description = "Identifier of the product", example = "42", required = true)
            @PathVariable Long id
    );

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a product", description = "Creates a new product in the catalog. The SKU must be unique.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Product created",
                    content = @Content(schema = @Schema(implementation = ProductResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "The request body is invalid",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "The referenced category does not exist",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "A product with the same SKU already exists",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    ProductResponse create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Product to create",
                    required = true
            )
            @Valid @RequestBody ProductRequest request
    );

    @PutMapping("/{id}")
    @Operation(summary = "Update a product", description = "Replaces the mutable fields of an existing product. The SKU must remain unique.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Product updated",
                    content = @Content(schema = @Schema(implementation = ProductResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "The request body is invalid",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "The product or the referenced category does not exist",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "A different product already uses the same SKU",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    ProductResponse update(
            @Parameter(description = "Identifier of the product to update", example = "42", required = true)
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "New product values",
                    required = true
            )
            @Valid @RequestBody ProductRequest request
    );

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a product", description = "Permanently removes a product from the catalog.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Product deleted"),
            @ApiResponse(
                    responseCode = "404",
                    description = "No product exists with the given id",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    void delete(
            @Parameter(description = "Identifier of the product to delete", example = "42", required = true)
            @PathVariable Long id
    );
}
