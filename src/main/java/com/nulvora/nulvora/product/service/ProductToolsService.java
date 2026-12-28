package com.nulvora.nulvora.product.service;


import com.nulvora.nulvora.product.dto.request.ProductSearchInput;
import com.nulvora.nulvora.product.dto.response.ProductSumaryResponse;
import com.nulvora.nulvora.product.entity.Product;
import com.nulvora.nulvora.product.repository.ProductRepository;
import com.nulvora.nulvora.product.specification.ProductSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProductToolsService {

    private static final int DEFAULT_LIMIT = 5;
    private static final int MAX_LIMIT = 20;
    private final ProductRepository productRepository;
    private final ProductService productService;


    @Tool(
            name = "searchProducts",
            description = """
            Pesquisa produtos no catálogo da Nulvora.
            Permite pesquisar por nome, categoria, preço mínimo,
            preço máximo e quantidade de resultados.
            """
    )
    public List<ProductSumaryResponse> searchProducts(

            @ToolParam(description = "Nome ou palavras-chave do produto")
            String query,

            @ToolParam(description = "ID da categoria")
            Long categoryId,

            @ToolParam(description = "Preço mínimo")
            BigDecimal minPrice,

            @ToolParam(description = "Preço máximo")
            BigDecimal maxPrice,

            @ToolParam(description = "Quantidade de resultados desejada, máximo 20")
            Integer limit
    ) {
        ProductSearchInput input = new ProductSearchInput(
                query,
                categoryId,
                minPrice,
                maxPrice,
                limit
        );

        return search(input).getContent();
    }


    private Page<ProductSumaryResponse> search(ProductSearchInput input) {

        int limit = normalizeLimit(input.limit());

        Pageable pageable = PageRequest.of(
                0,
                limit,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Specification<Product> specification =
                ProductSpecification.withFilters(input);

        Page<Product> products = productRepository.findAll(specification, pageable);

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

        return productService.mapProductsWithPromotions(products, minPrices);
    }



    private int normalizeLimit(Integer limit) {
        if (limit == null || limit <= 0) {
            return DEFAULT_LIMIT;
        }

        return Math.min(limit, MAX_LIMIT);
    }
}
