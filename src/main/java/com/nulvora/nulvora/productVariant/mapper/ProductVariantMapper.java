package com.nulvora.nulvora.productVariant.mapper;

import com.nulvora.nulvora.product.dto.response.VariantPricing;
import com.nulvora.nulvora.product.entity.Product;
import com.nulvora.nulvora.productImg.dto.response.ProductImgResponse;
import com.nulvora.nulvora.productImg.entity.ProductImg;
import com.nulvora.nulvora.productVariant.dto.request.ProductVariantRequest;
import com.nulvora.nulvora.productVariant.dto.request.ProductVariantUpdateRequest;
import com.nulvora.nulvora.productVariant.dto.response.ProductVariantAttributesResponse;
import com.nulvora.nulvora.productVariant.dto.response.ProductVariantCartResponse;
import com.nulvora.nulvora.productVariant.dto.response.ProductVariantDetailsResponse;
import com.nulvora.nulvora.productVariant.dto.response.ProductVariantResponse;
import com.nulvora.nulvora.productVariant.entity.ProductVariant;
import com.nulvora.nulvora.upload.utils.MediaUtils;
import com.nulvora.nulvora.variantAttribute.entity.VariantAttribute;
import org.mapstruct.*;

import java.util.List;
import com.nulvora.nulvora.upload.utils.MediaUtils;

@Mapper(componentModel = "spring",  imports = MediaUtils.class)
public interface ProductVariantMapper {


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "sku", ignore = true)
    @Mapping(target = "product", source = "product")
    @Mapping(target = "reviews", ignore = true)
    @Mapping(target = "productImgs", ignore = true)
    @Mapping(target = "variantAttributes", ignore = true)
    @Mapping(target = "defaultVariant", constant = "true")
    @Mapping(target = "active", constant = "true")
    ProductVariant toDefaultVariant(Product product);


    ProductVariant toEntity(ProductVariantRequest request);



    @Mapping(source = "product.name", target = "productName")
    @Mapping(source = "name", target = "variantName")
    @Mapping(source = "price", target = "originalPrice")
    @Mapping(source = "price", target = "price")
    @Mapping(source = "productImgs", target = "variantImgPrimary")
    ProductVariantCartResponse toProductVariantCartResponse(ProductVariant productVariant);


    // pegar so a foto primary das listas de imagens do produto
    default String getPrimaryImage(List<ProductImg> productImgs) {
        return productImgs.stream()
                .filter(ProductImg::isPrimary)
                .map(ProductImg::getImageUrl)
                .findFirst()
                .map(MediaUtils::toPublicUrl)
                .orElse(null);
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "reviews", ignore = true)
    @Mapping(target = "productImgs", ignore = true)
    @Mapping(target = "variantAttributes", ignore = true)
    @BeanMapping(
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
    )
    void updateEntity(
            ProductVariantUpdateRequest request,
            @MappingTarget ProductVariant productVariant
    );

    @Named("activeVariants")
    default List<ProductVariantResponse> mapActiveVariants(
            List<ProductVariant> variants
    ) {
        return variants.stream()
                .filter(ProductVariant::isActive)
                .map(this::toProductVariantResponse)
                .toList();
    }


    // o campo attributes do dto se refere a lista de variantAttributes
    @Mapping(target = "attributes", source = "variantAttributes")
    @Mapping(target = "productImgs", source = "productImgs")
    @Mapping(target = "isDefault", source = "defaultVariant")
    ProductVariantResponse toProductVariantResponse(ProductVariant productVariant);

    // o mapper tenta encontrar algum metodo que recebe "variantAttributes" e acha esse
    @Mapping(
            target = "attributeName", // o campo attributeName vai receber o nome do atributo (navega entre as chaves)
            source = "option.productAttribute.name"
    )
    @Mapping(
            target = "optionName", // campo optionName recebe o valor
            source = "option.value"
    )
    ProductVariantAttributesResponse toAttributeResponse(
            VariantAttribute variantAttribute
    );

    @Mapping(target = "primary", source = "primary")
    @Mapping(
            target = "imageUrl",
            expression = "java(MediaUtils.toPublicUrl(productImg.getImageUrl()))"
    )
    ProductImgResponse toImgResponse(ProductImg productImg);


    @Mapping(target = "originalPrice", source = "variant.price")
    @Mapping(target = "finalPrice", source = "pricing.finalPrice")
    @Mapping(target = "discountPercentage", source = "pricing.discountPercentage")
    @Mapping(target = "attributes", source = "variant.variantAttributes")
    @Mapping(target = "isDefault", source = "variant.defaultVariant")
    ProductVariantDetailsResponse toDetailsResponse(
            ProductVariant variant,
            VariantPricing pricing
    );

}
