package com.bandarusilks.api.catalog.service;

import com.bandarusilks.api.catalog.dto.CategoryDto;
import com.bandarusilks.api.catalog.model.Category;
import com.bandarusilks.api.catalog.repository.CategoryRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public List<CategoryDto> findAll() {
        return categoryRepository.findAll().stream().map(this::toDto).toList();
    }

    private CategoryDto toDto(Category c) {
        return new CategoryDto(c.getId(), c.getName(), c.getSlug(), c.getImageUrl(), c.getDescription());
    }
}
