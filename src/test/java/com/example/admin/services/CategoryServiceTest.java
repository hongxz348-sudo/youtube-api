package com.example.admin.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.admin.dto.CategoryRequestDto;
import com.example.admin.dto.CategoryResponseDto;
import com.example.admin.mapper.CategoryMapper;
import com.example.entity.Category;
import com.example.repository.CategoryRepository;

class CategoryServiceTest {

    private final CategoryRepository categoryRepository =
            mock(CategoryRepository.class);
    private final CategoryMapper categoryMapper = new CategoryMapper();
    private final CategoryService categoryService =
            new CategoryService(categoryRepository, categoryMapper);

    @Test
    void createCategoryTrimsNameAndReturnsResponse() {
        CategoryRequestDto request =
                new CategoryRequestDto("  Music  ", "Music videos");

        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CategoryResponseDto response =
                categoryService.createCategory(request);

        assertEquals("Music", response.getName());
        assertEquals("Music videos", response.getDescription());
    }

    @Test
    void createCategoryRejectsDuplicateName() {
        when(categoryRepository.existsByNameIgnoreCase("Music"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> categoryService.createCategory(
                        new CategoryRequestDto("Music", null)));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }

    @Test
    void updateCategoryChangesExistingCategory() {
        UUID categoryId = UUID.randomUUID();
        Category category = new Category();
        category.setName("Old");

        when(categoryRepository.findById(categoryId))
                .thenReturn(Optional.of(category));
        when(categoryRepository.existsByNameIgnoreCaseAndIdNot(
                "New", categoryId)).thenReturn(false);
        when(categoryRepository.save(category)).thenReturn(category);

        CategoryResponseDto response = categoryService.updateCategory(
                categoryId,
                new CategoryRequestDto("New", "Updated"));

        assertEquals("New", response.getName());
        assertEquals("Updated", response.getDescription());
    }

    @Test
    void deleteCategoryDeletesExistingCategory() {
        UUID categoryId = UUID.randomUUID();
        when(categoryRepository.existsById(categoryId)).thenReturn(true);

        categoryService.deleteCategory(categoryId);

        verify(categoryRepository).deleteById(categoryId);
    }
}
