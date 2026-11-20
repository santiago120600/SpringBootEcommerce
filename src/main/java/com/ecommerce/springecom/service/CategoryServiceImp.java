package com.ecommerce.springecom.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.ecommerce.springecom.model.Category;
import com.ecommerce.springecom.repository.CategoryRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class CategoryServiceImp implements CategoryService {

    private CategoryRepository categoryRepository;

    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    public Category createCategory(Category category) {
        return categoryRepository.save(category);
    }

    @Override
    public Category updateCategory(Long id, Category category) {
        try {
            Category existingCategory = categoryRepository.findById(id).get();
            existingCategory.setCategoryName(category.getCategoryName());
            return categoryRepository.save(existingCategory);
        }catch(Exception e){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Category Not Found");
        }
    }

    @Override
    public void deleteCategory(Long id) {
        Boolean categoryExists = categoryRepository.findById(id).isPresent();
        if (categoryExists) {
            categoryRepository.deleteById(id);
        }else{
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Category Not Found");
        }
    }

}
