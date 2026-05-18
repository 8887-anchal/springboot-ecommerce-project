package com.demo.service;

import com.demo.dto.CategoryDTO;
import com.demo.dto.CategoryRequest;
import com.demo.entity.Category;
import com.demo.exception.ResourceNotFoundException;
import com.demo.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Cacheable("categories")
    public List<CategoryDTO> getAll() {
        return categoryRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "categories", key = "#id")
    public CategoryDTO getById(Long id) {
        return toDTO(categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category", "id", id)));
    }

    @Transactional
    @CacheEvict(value = "categories", allEntries = true)
    public CategoryDTO create(CategoryRequest req) {

        if (categoryRepository.existsByName(req.getName())) {
            throw new IllegalStateException("Category already exists: " + req.getName());
        }

        Category c = Category.builder()
                .name(req.getName())
                .description(req.getDescription())
                .build();

        return toDTO(categoryRepository.save(c));
    }

    @Transactional
    @CacheEvict(value = "categories", allEntries = true)
    public CategoryDTO update(Long id, CategoryRequest req) {

        Category c = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category", "id", id));

        c.setName(req.getName());
        c.setDescription(req.getDescription());

        return toDTO(categoryRepository.save(c));
    }

    @Transactional
    @CacheEvict(value = "categories", allEntries = true)
    public void delete(Long id) {

        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Category", "id", id);
        }

        categoryRepository.deleteById(id);
    }

    private CategoryDTO toDTO(Category c) {
        return CategoryDTO.builder()
                .id(c.getId())
                .name(c.getName())
                .description(c.getDescription())
                .productCount(c.getProducts() != null ? c.getProducts().size() : 0)
                .build();
    }
}