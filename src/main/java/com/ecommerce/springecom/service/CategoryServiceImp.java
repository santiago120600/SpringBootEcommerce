package com.ecommerce.springecom.service;

import java.util.ArrayList;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.ecommerce.springecom.exceptions.APIException;
import com.ecommerce.springecom.exceptions.ResourceNotFoundException;
import com.ecommerce.springecom.model.Category;
import com.ecommerce.springecom.payload.CategoryDTO;
import com.ecommerce.springecom.payload.ResponseWrapper;
import com.ecommerce.springecom.repository.CategoryRepository;
import com.ecommerce.springecom.util.FilterUtils;
import com.ecommerce.springecom.util.PaginationValidator;
import com.ecommerce.springecom.util.SortUtils;

import jakarta.persistence.criteria.Predicate;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class CategoryServiceImp implements CategoryService {

    private CategoryRepository categoryRepository;

    private ModelMapper modelMapper;

    @Override
    public ResponseWrapper<CategoryDTO> getAllCategories(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder,
            String categoryName) {
        PaginationValidator.validatePageNumberAndSize(pageNumber, pageSize);

        Sort sortByAndOrder = SortUtils.getSortByAndOrder(Category.class, sortBy, sortOrder);

        Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
        Page<Category> categoryPage = categoryRepository.findAll(buildCategorySpecification(categoryName), pageDetails);
        List<Category> categories = categoryPage.getContent();
        if (categories.isEmpty()) {
            throw new ResourceNotFoundException("Categories", "pageNumber", pageNumber.longValue());
        }

        List<CategoryDTO> categoryDTOs = categories.stream()
                .map(category -> modelMapper.map(category, CategoryDTO.class)).toList();
        ResponseWrapper<CategoryDTO> categoryResponse = new ResponseWrapper<>();
        categoryResponse.setContent(categoryDTOs);
        categoryResponse.setLastPage(categoryPage.isLast());
        categoryResponse.setPageNumber(categoryPage.getNumber());
        categoryResponse.setPageSize(categoryPage.getSize());
        categoryResponse.setTotalElements(categoryPage.getTotalElements());
        categoryResponse.setTotalPages(categoryPage.getTotalPages());
        return categoryResponse;
    }

    private Specification<Category> buildCategorySpecification(String categoryName) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            FilterUtils.addLikeFilter(predicates, cb, root.get("categoryName"), categoryName);
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    @Override
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        Category category = modelMapper.map(categoryDTO, Category.class);
        Category existingCategory = categoryRepository.findByCategoryName(category.getCategoryName());
        if(existingCategory != null){
            throw new APIException("Category with name " + category.getCategoryName() + " already exists");
        }
        return modelMapper.map(categoryRepository.save(category), CategoryDTO.class);
    }

    @Override
    public CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO) {
        Category category = modelMapper.map(categoryDTO, Category.class);
        categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", id));
        Category existingCategory = categoryRepository.findByCategoryName(category.getCategoryName());
        if (existingCategory != null && !existingCategory.getCategoryId().equals(id)) {
            throw new APIException("Category with name " + category.getCategoryName() + " already exists");
        }
        category.setCategoryId(id);
        return modelMapper.map(categoryRepository.save(category), CategoryDTO.class);
    }

    @Override
    public CategoryDTO deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", id));
        categoryRepository.delete(category);
        return modelMapper.map(category, CategoryDTO.class);
    }

    @Override
    public CategoryDTO getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", id));
        return modelMapper.map(category, CategoryDTO.class);
    }

}
