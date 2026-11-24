package com.ecommerce.springecom.service;

import com.ecommerce.springecom.model.Category;
import com.ecommerce.springecom.payload.CategoryResponse;

public interface CategoryService {
    CategoryResponse getAllCategories();
    Category getCategoryById(Long id);
    Category createCategory(Category category);
    Category updateCategory(Long id, Category category);
    void deleteCategory(Long id);
}
