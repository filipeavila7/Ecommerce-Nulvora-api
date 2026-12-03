package com.nulvora.nulvora.category.mapper;

import com.nulvora.nulvora.category.dto.request.CategoryRequest;
import com.nulvora.nulvora.category.dto.request.CategoryUpdateRequest;
import com.nulvora.nulvora.category.dto.response.CategoryResponse;
import com.nulvora.nulvora.category.entity.Category;
import com.nulvora.nulvora.upload.utils.MediaUtils;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",  imports = MediaUtils.class)
public interface CategoryMapper {

    Category toEntity(CategoryRequest request);

    @Mapping(
            target = "imageUrl",
            expression = "java(MediaUtils.toPublicUrl(category.getImageUrl()))"
    )
    CategoryResponse toCategoryResponse(Category category);

    @org.mapstruct.BeanMapping(
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
    )
    void updateCategory(
            CategoryUpdateRequest request,
            @MappingTarget Category category
    );
}