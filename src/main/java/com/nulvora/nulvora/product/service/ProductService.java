package com.nulvora.nulvora.product.service;

import com.nulvora.nulvora.category.entity.Category;
import com.nulvora.nulvora.category.repository.CategoryRepository;
import com.nulvora.nulvora.category.service.CategoryService;
import com.nulvora.nulvora.helper.GlobalHelperService;
import com.nulvora.nulvora.order.entity.Order;
import com.nulvora.nulvora.orderItens.entity.OrderItem;
import com.nulvora.nulvora.product.dto.request.ProductAttributeRequest;
import com.nulvora.nulvora.product.dto.request.ProductRequest;
import com.nulvora.nulvora.product.dto.request.ProductUpdateRequest;
import com.nulvora.nulvora.product.dto.response.ProductDetailsResponse;
import com.nulvora.nulvora.product.dto.response.ProductResponse;
import com.nulvora.nulvora.product.dto.response.ProductSumaryResponse;
import com.nulvora.nulvora.product.dto.response.VariantPricing;
import com.nulvora.nulvora.product.entity.Product;
import com.nulvora.nulvora.product.mapper.ProductMapper;
import com.nulvora.nulvora.product.repository.ProductRepository;
import com.nulvora.nulvora.product.specification.ProductSpecification;
import com.nulvora.nulvora.productAttribute.entity.ProductAttribute;
import com.nulvora.nulvora.productAttribute.service.ProductAttributeService;
import com.nulvora.nulvora.productAttributeOption.entity.ProductAttributeOption;
import com.nulvora.nulvora.productAttributeOption.service.ProductAttributeOptionService;
import com.nulvora.nulvora.productKeywords.service.ProductKeywordService;
import com.nulvora.nulvora.productVariant.dto.response.ProductVariantDetailsResponse;
import com.nulvora.nulvora.productVariant.entity.ProductVariant;
import com.nulvora.nulvora.productVariant.mapper.ProductVariantMapper;
import com.nulvora.nulvora.productVariant.service.ProductVariantService;
import com.nulvora.nulvora.promotionProduct.entity.PromotionProduct;
import com.nulvora.nulvora.promotionProduct.repository.PromotionProductRepository;
import com.nulvora.nulvora.promotions.entity.Promotion;
import com.nulvora.nulvora.promotions.service.PromotionService;
import com.nulvora.nulvora.review.dto.response.ReviewRatingSummary;
import com.nulvora.nulvora.review.service.ReviewService;
import com.nulvora.nulvora.upload.utils.MediaUtils;
import com.nulvora.nulvora.wishListItem.service.WishListItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final CategoryService categoryService;
    private final ProductAttributeService productAttributeService;
    private final ProductAttributeOptionService productAttributeOptionService;
    private final ProductVariantService productVariantService;
    private final ProductKeywordService productKeywordService;
    private final GlobalHelperService globalHelperService;
    private final PromotionService promotionService;
    private final PromotionProductRepository promotionProductRepository;
    private final ProductVariantMapper productVariantMapper;
    private final ProductPricingService productPricingService;
    private final WishListItemService wishListItemService;
    private final CategoryRepository categoryRepository;
    private final ReviewService reviewService;



    // ========== ROLE ADMIN ==========

    // criar produtos
    @Transactional
    public ProductResponse createProduct(ProductRequest request){
        // busca a categoria
        Category category = categoryService.getCategoryByIdOrThrow(request.categoryId());

        // cria o produto
        Product product = productMapper.toEntity(request);

        // relaciona com categoria
        product.setCategory(category);

        // cria os atributos e as opções para eles
        createAttributesAndOptions(product, request.attributes());

        // cria as keywords
        productKeywordService.createKeywords(product, request.keywords());

        // salva o produto
        Product productSave = productRepository.save(product);

        // cria uma variante padrão para o produto criado
        productVariantService.createStandardVariant(product);

        return productMapper.toProductResponse(productSave);

    }

    // editar produtos
    @Transactional
    public ProductResponse updateProduct(Long productId, ProductUpdateRequest request){
        Product product = globalHelperService.getActiveProductOrThrow(productId);

        // atualiza somente os campos que não são nulos
        productMapper.updateEntity(request, product);

        // edita a categoria
        if (request.categoryId() != null){
            Category category = categoryService.getCategoryByIdOrThrow(request.categoryId());
            product.setCategory(category);
        }

        return productMapper.toProductResponse(productRepository.save(product));
    }

    // criar atributos e opções para o produto
    private void createAttributesAndOptions(Product product, List<ProductAttributeRequest> request){
        for (ProductAttributeRequest attribute : request){
            ProductAttribute productAttribute = productAttributeService
                    .createProductAttribute(product, attribute.name());

            // garante o relacionamento dos 2 lados
            product.addProductAttribute(productAttribute);

            // cria as opções para cada atributo
            for (String option : attribute.options()){
                ProductAttributeOption attributeOption = productAttributeOptionService
                        .createAttributeOption(productAttribute, option);

                // garante o relacionamento dos 2 lados
                productAttribute.addOption(attributeOption);
            }
        }
    }


    // ========== ROLE USER ==========

    // get de todos os produtos ativos juntamente com o menor preço dentre as suas variantes
    public Page<ProductSumaryResponse> getAllProducts(Pageable pageable){
        return productRepository.findAllSummaries(pageable);
    }

    // detalhes de um produto
    public ProductDetailsResponse getProductDetails(Long productId) {

        Product product = globalHelperService.getActiveProductOrThrow(productId);

        PromotionProduct promotionProduct = promotionProductRepository
                .findByProduct(product)
                .orElse(null);

        boolean hasActivePromotion = promotionProduct != null
                && promotionProduct.getPromotion().isActive()
                && promotionService.isValidPromotion(promotionProduct.getPromotion().getId());

        List<ProductVariantDetailsResponse> variants =
                product.getProductVariants().stream()
                        .filter(ProductVariant::isActive)
                        .map(variant -> {

                            VariantPricing pricing = productPricingService.calculate(
                                    variant.getPrice(),
                                    hasActivePromotion
                                            ? promotionProduct.getPromotion()
                                            : null
                            );

                            return productVariantMapper.toDetailsResponse(
                                    variant,
                                    pricing
                            );
                        })
                        .toList();

        ReviewRatingSummary ratingSummary =
                reviewService.getRatingSummary(productId);

        return productMapper.toDetailsResponse(
                product,
                variants,
                wishListItemService.isInWishList(productId),
                ratingSummary
        );
    }


    // pesquisar produtos pelo nome, descrição, sku e keywords
    public Page<ProductSumaryResponse> search(
            String search,
            Pageable pageable
    ) {
        Specification<Product> spec = ProductSpecification.isActive();

        if (search != null && !search.isBlank()) {
            spec = spec.and(ProductSpecification.searchText(search));
        }

        Page<Product> products = productRepository.findAll(spec, pageable);

        if (products.isEmpty()) {
            return Page.empty(pageable);
        }

        List<Long> productIds = products.getContent()
                .stream()
                .map(Product::getId)
                .toList();

        Map<Long, BigDecimal> minPrices = new HashMap<>();

        productRepository.findMinPricesByProductIds(productIds)
                .forEach(row -> minPrices.put(
                        (Long) row[0],
                        (BigDecimal) row[1]
                ));

        return mapProductsWithPromotions(products, minPrices);
    }

    // pegar produtos recentes de até 30 dias atrás
    public Page<ProductSumaryResponse> getRecentProducts(Pageable pageable) {
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);

        Page<Product> products = productRepository.findByActiveTrueAndCreatedAtAfter(
                thirtyDaysAgo,
                pageable
        );

        if (products.isEmpty()) {
            return Page.empty(pageable);
        }

        List<Long> productIds = products.getContent()
                .stream()
                .map(Product::getId)
                .toList();

        Map<Long, BigDecimal> minPrices = new HashMap<>();

        // pega o preço mínimo
        productRepository.findMinPricesByProductIds(productIds)
                .forEach(row -> minPrices.put(
                        (Long) row[0],
                        (BigDecimal) row[1]
                ));


        return mapProductsWithPromotions(products, minPrices);
    }

    // pegar todos os produtos de uma categoria
    public Page<ProductSumaryResponse> getProductsByCategory(Pageable pageable, Long categoryId){

        if (!categoryRepository.existsById(categoryId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Categoria não encontrada"
            );
        }

        Page<Product> products = productRepository.findAllByCategoryId(categoryId, pageable);

        if (products.isEmpty()) {
            return Page.empty(pageable);
        }

        List<Long> productIds = products.getContent()
                .stream()
                .map(Product::getId)
                .toList();

        Map<Long, BigDecimal> minPrices = new HashMap<>();

        // pega o preço mínimo
        productRepository.findMinPricesByProductIds(productIds)
                .forEach(row -> minPrices.put(
                        (Long) row[0],
                        (BigDecimal) row[1]
                ));


        return mapProductsWithPromotions(products, minPrices);
    }

    // mapear para productSumaryResponse passando o menor preço dentre as variantes do produto
    public Page<ProductSumaryResponse> mapProductsWithPromotions(
            Page<Product> products,
            Map<Long, BigDecimal> minPrices
    ) {
        if (products.isEmpty()) {
            return Page.empty(products.getPageable());
        }

        List<Long> productIds = products.getContent().stream()
                .map(Product::getId)
                .toList();

        Map<Long, BigDecimal> discounts = new HashMap<>();

        promotionProductRepository.findActiveDiscountsByProductIds(
                productIds,
                LocalDateTime.now()
        ).forEach(row -> discounts.put(
                (Long) row[0],
                (BigDecimal) row[1]
        ));

        return products.map(product -> {
            BigDecimal minorPrice = minPrices.get(product.getId());
            BigDecimal discount = discounts.get(product.getId());

            BigDecimal promotionalPrice = discount == null
                    ? null
                    : minorPrice.subtract(
                    promotionService.calculatePromotionDiscount(minorPrice, discount)
            );

            return toSummary(product, minorPrice, promotionalPrice, discount);
        });
    }

    // calcular vendas totais de um produto
    public void sumTotalSales(Order order){
        Map<Product, Integer> salesByProduct = new HashMap<>();

        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProductVariant().getProduct();

            salesByProduct.merge(
                    product,
                    item.getQuantity(),
                    Integer::sum
            );
        }

        salesByProduct.forEach((product, quantity) -> {
            product.setTotalSales(product.getTotalSales() + quantity);
        });
    }


    private ProductSumaryResponse toSummary(
            Product product,
            BigDecimal minorPrice,
            BigDecimal promotionalPrice,
            BigDecimal discountValue
    ) {
        return new ProductSumaryResponse(
                product.getId(),
                product.getName(),
                MediaUtils.toPublicUrl(product.getImageUrl()),
                minorPrice,
                promotionalPrice,
                discountValue
        );
    }



}
