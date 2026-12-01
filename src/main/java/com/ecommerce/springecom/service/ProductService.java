package com.ecommerce.springecom.service;

import org.springframework.web.multipart.MultipartFile;

import com.ecommerce.springecom.payload.ProductDTO;
import com.ecommerce.springecom.payload.ProductResponse;

public interface ProductService {

    ProductResponse getAllProducts(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);

    ProductDTO getProductById(Long id);

    ProductDTO createProduct(ProductDTO ProductDTO, Long categoryId);

    ProductDTO updateProduct(Long id, ProductDTO ProductDTO);

    ProductDTO deleteProduct(Long id);

    ProductResponse getProductsByCategory(Long categoryId, Integer pageNumber, Integer pageSize, String sortBy,
            String sortOrder);

    ProductResponse getProductsByKeyword(String keyword, Integer pageNumber, Integer pageSize, String sortBy,
            String sortOrder);

    ProductDTO updateProductImage(Long productId, MultipartFile image);

    Long getProductCount();

    ProductResponse getProductsBySeller(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);
}
