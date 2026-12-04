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
import org.springframework.web.bind.annotation.ResponseStatus;

@RequestMapping("/api/categories")
@Tag(name = "Categories", description = "Create, read, update and delete product categories, including the category tree.")
public interface CategoryApi {

    @GetMapping("/tree")
    @Operation(
            summary = "Get the category tree",
            description = "Returns the category hierarchy as a nested tree of root nodes, each carrying its children."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Category tree returned successfully",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = CategoryResponse.class)))
            )
    })
    List<CategoryResponse> tree();

    @GetMapping
    @Operation(
            summary = "List categories",
            description = "Returns every category as a flat list ordered by name. Child collections are empty."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Categories returned successfully",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = CategoryResponse.class)))
            )
    })
    List<CategoryResponse> list();

    @GetMapping("/{id}")
    @Operation(summary = "Get a category by id", description = "Returns a single category with its parent reference and product count.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Category found",
                    content = @Content(schema = @Schema(implementation = CategoryResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No category exists with the given id",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    CategoryResponse get(
            @Parameter(description = "Identifier of the category", example = "1", required = true)
            @PathVariable Long id
    );

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create a category",
            description = "Creates a new category. Sibling categories must have unique names; omit parentId to create a root category."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Category created",
                    content = @Content(schema = @Schema(implementation = CategoryResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "The request body is invalid",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "The referenced parent category does not exist",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "A category with the same name already exists at this level",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    CategoryResponse create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Category to create",
                    required = true
            )
            @Valid @RequestBody CategoryRequest request
    );

    @PutMapping("/{id}")
    @Operation(
            summary = "Update a category",
            description = "Replaces the name, description and parent of an existing category. A category cannot be moved below itself or one of its descendants."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Category updated",
                    content = @Content(schema = @Schema(implementation = CategoryResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "The request body is invalid",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "The category or the referenced parent category does not exist",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "The new name collides with a sibling or the move would create a cycle",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    CategoryResponse update(
            @Parameter(description = "Identifier of the category to update", example = "1", required = true)
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "New category values",
                    required = true
            )
            @Valid @RequestBody CategoryRequest request
    );

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Delete a category",
            description = "Permanently removes a category. The category must not have child categories or contain products."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Category deleted"),
            @ApiResponse(
                    responseCode = "404",
                    description = "No category exists with the given id",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "The category still has child categories or products",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    void delete(
            @Parameter(description = "Identifier of the category to delete", example = "1", required = true)
            @PathVariable Long id
    );
}
