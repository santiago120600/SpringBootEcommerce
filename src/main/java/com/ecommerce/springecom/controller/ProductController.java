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
import org.springframework.web.multipart.MultipartFile;

import com.ecommerce.springecom.config.AppConstants;
import com.ecommerce.springecom.payload.APIResponse;
import com.ecommerce.springecom.payload.ProductDTO;
import com.ecommerce.springecom.payload.ResponseWrapper;
import com.ecommerce.springecom.service.ProductService;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api")
@Tag(name = "Products", description = "Endpoints for managing products")
@AllArgsConstructor
public class ProductController {

    private ProductService productService;

    @GetMapping("/public/products")
    @Operation(summary = "Get all products", description = "Returns a paginated, sorted and filtered list of all products")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully")
    })
    public ResponseEntity<ResponseWrapper<ProductDTO>> getAllProducts(
            @Parameter(description = "Page number") @RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @Parameter(description = "Page size") @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
            @Parameter(description = "Field to sort by") @RequestParam(name = "sortBy", defaultValue = AppConstants.SORT_PRODUCTS_BY, required = false) String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(name = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder,
            @Parameter(description = "Partial, case-insensitive product name filter") @RequestParam(required = false) String productName,
            @Parameter(description = "Partial, case-insensitive description filter") @RequestParam(required = false) String description) {
        return new ResponseEntity<>(productService.getAllProducts(pageNumber, pageSize, sortBy, sortOrder,
                productName, description), HttpStatus.OK);
    }

    @GetMapping("/public/categories/{categoryId}/products")
    @Operation(summary = "Get products by category", description = "Returns a paginated, sorted and filtered list of products in a category")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully")
    })
    public ResponseEntity<ResponseWrapper<ProductDTO>> getProducstByCategory(
            @Parameter(description = "Category ID") @PathVariable Long categoryId,
            @Parameter(description = "Page number") @RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @Parameter(description = "Page size") @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
            @Parameter(description = "Field to sort by") @RequestParam(name = "sortBy", defaultValue = AppConstants.SORT_PRODUCTS_BY, required = false) String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(name = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder,
            @Parameter(description = "Partial, case-insensitive product name filter") @RequestParam(required = false) String productName,
            @Parameter(description = "Partial, case-insensitive description filter") @RequestParam(required = false) String description) {
        return new ResponseEntity<>(
                productService.getProductsByCategory(categoryId, pageNumber, pageSize, sortBy, sortOrder,
                        productName, description),
                HttpStatus.OK);
    }

    @GetMapping("public/products/keyword/{keyword}")
    @Operation(summary = "Search products by keyword", description = "Returns a paginated, sorted and filtered list of products matching a keyword")
    @ApiResponses({
            @ApiResponse(responseCode = "302", description = "Products found")
    })
    public ResponseEntity<ResponseWrapper<ProductDTO>> getProducstByKeyword(
            @Parameter(description = "Search keyword") @PathVariable String keyword,
            @Parameter(description = "Page number") @RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @Parameter(description = "Page size") @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
            @Parameter(description = "Field to sort by") @RequestParam(name = "sortBy", defaultValue = AppConstants.SORT_PRODUCTS_BY, required = false) String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(name = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder,
            @Parameter(description = "Partial, case-insensitive product name filter") @RequestParam(required = false) String productName,
            @Parameter(description = "Partial, case-insensitive description filter") @RequestParam(required = false) String description) {
        return new ResponseEntity<>(
                productService.getProductsByKeyword(keyword, pageNumber, pageSize, sortBy, sortOrder,
                        productName, description),
                HttpStatus.FOUND);
    }

    @GetMapping("/public/products/{productId}")
    @Operation(summary = "Get product by ID", description = "Returns a single product by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product retrieved successfully")
    })
    public ResponseEntity<ProductDTO> getProductById(@Parameter(description = "Product ID") @RequestParam Long productId) {
        return new ResponseEntity<>(productService.getProductById(productId), HttpStatus.OK);
    }

    @PostMapping("/admin/categories/{categoryId}/product")
    @Operation(summary = "Create product", description = "Creates a new product in a category")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Product created successfully")
    })
    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody ProductDTO productDTO,
            @Parameter(description = "Category ID") @PathVariable Long categoryId) {
        return new ResponseEntity<>(productService.createProduct(productDTO, categoryId), HttpStatus.CREATED);
    }

    @PutMapping("/admin/products/{productId}")
    @Operation(summary = "Update product", description = "Updates an existing product by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product updated successfully")
    })
    public ResponseEntity<ProductDTO> updateProduct(@Parameter(description = "Product ID") @PathVariable Long productId,
            @Valid @RequestBody ProductDTO productDTO) {
        return new ResponseEntity<>(productService.updateProduct(productId, productDTO), HttpStatus.OK);
    }

    @PutMapping("/public/products/{productId}/image")
    @Operation(summary = "Update product image", description = "Uploads and updates the image for a product")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product image updated successfully")
    })
    public ResponseEntity<ProductDTO> updateProductImage(@Parameter(description = "Product ID") @PathVariable Long productId,
        @Parameter(description = "Image file to upload") @RequestParam("image") MultipartFile image) {
        return new ResponseEntity<>(productService.updateProductImage(productId, image), HttpStatus.OK);
    }

    @DeleteMapping("/admin/products/{productId}")
    @Operation(summary = "Delete product", description = "Deletes a product by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product deleted successfully")
    })
    public ResponseEntity<APIResponse> deleteProduct(@Parameter(description = "Product ID") @PathVariable Long productId) {
        productService.deleteProduct(productId);
        return new ResponseEntity<>(new APIResponse("Product deleted successfully", true), HttpStatus.OK);
    }

    @GetMapping("/seller/products")
    @Operation(summary = "Get seller products", description = "Returns a paginated, sorted and filtered list of products for the authenticated seller")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Seller products retrieved successfully")
    })
    public ResponseEntity<ResponseWrapper<ProductDTO>> getProductsBySeller(
            @Parameter(description = "Page number") @RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @Parameter(description = "Page size") @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
            @Parameter(description = "Field to sort by") @RequestParam(name = "sortBy", defaultValue = AppConstants.SORT_PRODUCTS_BY, required = false) String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(name = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder,
            @Parameter(description = "Partial, case-insensitive product name filter") @RequestParam(required = false) String productName,
            @Parameter(description = "Partial, case-insensitive description filter") @RequestParam(required = false) String description) {
        return new ResponseEntity<>(productService.getProductsBySeller(pageNumber, pageSize, sortBy, sortOrder,
                productName, description), HttpStatus.OK);
    }

}
