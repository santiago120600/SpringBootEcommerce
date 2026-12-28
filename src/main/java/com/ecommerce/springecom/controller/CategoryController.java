package com.ecommerce.springecom.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.springecom.config.AppConstants;
import com.ecommerce.springecom.payload.APIResponse;
import com.ecommerce.springecom.payload.CategoryDTO;
import com.ecommerce.springecom.payload.ResponseWrapper;
import com.ecommerce.springecom.service.CategoryService;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api")
@Tag(name = "Categories", description = "Endpoints for managing categories")
public class CategoryController {

    private CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/public/categories")
    @Operation(summary = "Get all categories", description = "Returns a paginated, sorted and filtered list of all categories")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categories retrieved successfully")
    })
    public ResponseEntity<ResponseWrapper<CategoryDTO>> getAllCategories(
        @Parameter(description = "Page number") @RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
        @Parameter(description = "Page size") @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
        @Parameter(description = "Field to sort by") @RequestParam(name = "sortBy", defaultValue = AppConstants.SORT_CATEGORIES_BY, required = false) String sortBy,
        @Parameter(description = "Sort direction (asc/desc)") @RequestParam(name = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder,
        @Parameter(description = "Partial, case-insensitive category name filter") @RequestParam(required = false) String categoryName
    ) {
        return new ResponseEntity<>(categoryService.getAllCategories(pageNumber, pageSize, sortBy, sortOrder, categoryName),
                HttpStatus.OK);
    }

    @GetMapping("/public/categories/{id}")
    @Operation(summary = "Get category by ID", description = "Returns a single category by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Category retrieved successfully")
    })
    public ResponseEntity<CategoryDTO> getCategoryById(@Parameter(description = "Category ID") @PathVariable Long id) {
        return new ResponseEntity<>(categoryService.getCategoryById(id), HttpStatus.OK);
    }

    @PostMapping("/admin/category")
    @Operation(summary = "Create category", description = "Creates a new category")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Category created successfully")
    })
    public ResponseEntity<CategoryDTO> createCategory(@Valid @RequestBody CategoryDTO categoryDTO) {
        return new ResponseEntity<>(categoryService.createCategory(categoryDTO), HttpStatus.CREATED);
    }

    @PutMapping("/admin/categories/{id}")
    @Operation(summary = "Update category", description = "Updates an existing category by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Category updated successfully")
    })
    public ResponseEntity<CategoryDTO> updateCategory(@Parameter(description = "Category ID") @PathVariable Long id,
            @Valid @RequestBody CategoryDTO categoryDTO) {
        return new ResponseEntity<>(categoryService.updateCategory(id, categoryDTO), HttpStatus.OK);
    }

    @DeleteMapping("/admin/categories/{id}")
    @Operation(summary = "Delete category", description = "Deletes a category by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Category deleted successfully")
    })
    public ResponseEntity<APIResponse> deleteCategory(@Parameter(description = "Category ID") @PathVariable Long id) {
        categoryService.deleteCategory(id);
        return new ResponseEntity<>(new APIResponse("Category deleted successfully", true), HttpStatus.OK);
    }

}
