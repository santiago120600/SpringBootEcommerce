package com.ecommerce.springecom.service;

import com.ecommerce.springecom.payload.CategoryDTO;
import com.ecommerce.springecom.payload.ResponseWrapper;

public interface CategoryService {
    ResponseWrapper<CategoryDTO> getAllCategories(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder,
            String categoryName);
    CategoryDTO getCategoryById(Long id);
    CategoryDTO createCategory(CategoryDTO categoryDTO);
    CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO);
    CategoryDTO deleteCategory(Long id);
}
