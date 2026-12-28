package com.nulvora.nulvora.product.mapper;

import com.nulvora.nulvora.product.dto.request.ProductRequest;
import com.nulvora.nulvora.product.dto.request.ProductUpdateRequest;
import com.nulvora.nulvora.product.dto.response.*;
import com.nulvora.nulvora.product.entity.Product;
import com.nulvora.nulvora.productAttribute.entity.ProductAttribute;
import com.nulvora.nulvora.productAttributeOption.entity.ProductAttributeOption;
import com.nulvora.nulvora.productKeywords.entity.ProductKeyword;
import com.nulvora.nulvora.productVariant.dto.response.ProductVariantDetailsResponse;
import com.nulvora.nulvora.productVariant.entity.ProductVariant;
import com.nulvora.nulvora.productVariant.mapper.ProductVariantMapper;
import com.nulvora.nulvora.review.dto.response.ReviewRatingSummary;
import org.mapstruct.*;
import com.nulvora.nulvora.upload.utils.MediaUtils;

import java.util.List;

@Mapper(componentModel = "spring",  uses = {ProductVariantMapper.class},  imports = MediaUtils.class)
public interface ProductMapper {

    // transformar dto em entidade
    Product toEntity(ProductRequest request);

    // transformar produto em productResponse
    @Mapping(
            target = "imageUrl",
            expression = "java(MediaUtils.toPublicUrl(product.getImageUrl()))"
    )
    @Mapping(target = "attributes", source = "productAttributes")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "isActive", source = "active")
    ProductResponse toProductResponse(Product product);

    // transformar ProductAttribute em ProductAttributeResponse
    ProductAttributeResponse toProductAttributeResponse(ProductAttribute productAttribute);

    // transformar ProductKeyword em ProductKeywordResponse
    ProductKeywordResponse toProductKeywordResponse(ProductKeyword productKeyword);

    // transformar ProductAttributeOption em  AttributeOptionResponse
    AttributeOptionResponse toOptionResponse(ProductAttributeOption option);

    // atualizar somente campos não nulos de product
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "productVariants", ignore = true)
    @Mapping(target = "productAttributes", ignore = true)
    @Mapping(target = "category", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(ProductUpdateRequest request, @MappingTarget Product product);

    @Mapping(target = "productVariants", source = "variants")
    @Mapping(target = "categoryName", source = "product.category.name")
    @Mapping(target = "ratingSummary", source = "ratingSummary")
    ProductDetailsResponse toDetailsResponse(
            Product product,
            List<ProductVariantDetailsResponse> variants,
            boolean isInWishlist,
            ReviewRatingSummary ratingSummary
    );


}
