package com.ecommerce.springecom.service;

import org.springframework.web.multipart.MultipartFile;

import com.ecommerce.springecom.payload.ProductDTO;
import com.ecommerce.springecom.payload.ResponseWrapper;

public interface ProductService {

    ResponseWrapper<ProductDTO> getAllProducts(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder,
            String productName, String description);

    ProductDTO getProductById(Long id);

    ProductDTO createProduct(ProductDTO ProductDTO, Long categoryId);

    ProductDTO updateProduct(Long id, ProductDTO ProductDTO);

    ProductDTO deleteProduct(Long id);

    ResponseWrapper<ProductDTO> getProductsByCategory(Long categoryId, Integer pageNumber, Integer pageSize, String sortBy,
            String sortOrder, String productName, String description);

    ResponseWrapper<ProductDTO> getProductsByKeyword(String keyword, Integer pageNumber, Integer pageSize, String sortBy,
            String sortOrder, String productName, String description);

    ProductDTO updateProductImage(Long productId, MultipartFile image);

    ResponseWrapper<ProductDTO> getProductsBySeller(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder,
            String productName, String description);
}
