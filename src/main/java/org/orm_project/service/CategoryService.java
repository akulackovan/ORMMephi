package org.orm_project.service;

import lombok.RequiredArgsConstructor;
import org.orm_project.dto.request.CategoryRequest;
import org.orm_project.dto.response.CategoryResponse;
import org.orm_project.entity.Category;
import org.orm_project.exceptions.BusinessLogicException;
import org.orm_project.exceptions.DuplicateResourceException;
import org.orm_project.exceptions.ResourceNotFoundException;
import org.orm_project.mapper.DtoMapper;
import org.orm_project.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {

        if (categoryRepository.existsByName(request.name())) {
            throw new DuplicateResourceException("Category with name " + request.name() + " already exists");
        }

        Category category = new Category();
        category.setName(request.name());

        Category savedCategory = categoryRepository.save(category);

        return DtoMapper.toCategoryResponse(savedCategory);
    }

    public CategoryResponse getCategoryById(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        return DtoMapper.toCategoryResponse(category);
    }

    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream().map(DtoMapper::toCategoryResponse).toList();
    }

    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        if (!category.getName().equals(request.name()) && categoryRepository.existsByName(request.name())) {
            throw new DuplicateResourceException("Category with name " + request.name() + " already exists");
        }

        category.setName(request.name());

        return DtoMapper.toCategoryResponse(category);
    }

    @Transactional
    public void deleteCategory(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        if (!category.getCourses().isEmpty()) {
            throw new BusinessLogicException("Cannot delete category that contains courses");
        }

        categoryRepository.delete(category);
    }

}
