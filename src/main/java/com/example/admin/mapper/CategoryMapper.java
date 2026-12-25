package com.example.admin.mapper;

import org.springframework.stereotype.Component;

import com.example.admin.dto.CategoryRequestDto;
import com.example.admin.dto.CategoryResponseDto;
import com.example.entity.Category;

@Component
public class CategoryMapper {

    public Category toEntity(CategoryRequestDto request) {
        Category category = new Category();
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        return category;
    }

    public CategoryResponseDto toResponse(Category category) {
        return new CategoryResponseDto(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getCreatedAt(),
                category.getUpdatedAt());
    }
}
