package com.ecommerce.springecom.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.ecommerce.springecom.model.Category;

@Service
public class CategoryServiceImp implements CategoryService {

    private List<Category> categories = new ArrayList<>();

    @Override
    public List<Category> getAllCategories() {
        return categories;
    }

    @Override
    public Category createCategory(Category category) {
        categories.add(category);
        return category;
    }

    @Override
    public Category updateCategory(Long id, Category category) {
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).getCategoryId().equals(id)) {
                categories.set(i, category);
                return category;
            }
        }
        return null; // or throw an exception if the category with the given id is not found
    }

    @Override
    public void deleteCategory(Long id) {
        categories.removeIf(cat -> cat.getCategoryId().equals(id));
    }

}
