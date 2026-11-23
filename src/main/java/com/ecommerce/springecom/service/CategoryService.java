package com.ecommerce.springecom.service;

import java.util.List;

import com.ecommerce.springecom.model.Category;

public interface CategoryService {
    List<Category> getAllCategories();
    Category getCategoryById(Long id);
    Category createCategory(Category category);
    Category updateCategory(Long id, Category category);
    void deleteCategory(Long id);
}
