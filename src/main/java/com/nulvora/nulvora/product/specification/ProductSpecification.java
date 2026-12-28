
package com.nulvora.nulvora.product.specification;

import com.nulvora.nulvora.product.dto.request.ProductSearchInput;
import com.nulvora.nulvora.product.entity.Product;
import com.nulvora.nulvora.productKeywords.entity.ProductKeyword;
import com.nulvora.nulvora.productVariant.entity.ProductVariant;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class ProductSpecification {

    // Retorna somente produtos ativos
    public static Specification<Product> isActive() {
        return (root, query, cb) ->
                cb.isTrue(root.get("active"));
    }

    // Pesquisa nome, descrição, keywords e SKU
    public static Specification<Product> searchText(String search) {

        return (root, query, cb) -> {

            String pattern = "%" + search.trim().toLowerCase() + "%";

            Predicate nameMatch = cb.like(
                    cb.lower(root.get("name")),
                    pattern
            );

            Predicate descriptionMatch = cb.like(
                    cb.lower(root.get("description")),
                    pattern
            );

            // Subquery para pesquisar nas keywords
            Subquery<Integer> keywordSubquery =
                    query.subquery(Integer.class);

            Root<ProductKeyword> keywordRoot =
                    keywordSubquery.from(ProductKeyword.class);

            keywordSubquery.select(cb.literal(1));

            keywordSubquery.where(
                    cb.equal(
                            keywordRoot.get("product").get("id"),
                            root.get("id")
                    ),
                    cb.like(
                            cb.lower(keywordRoot.get("keyword")),
                            pattern
                    )
            );

            Predicate keywordMatch = cb.exists(keywordSubquery);

            // Subquery para pesquisar pelo SKU
            Subquery<Integer> variantSubquery =
                    query.subquery(Integer.class);

            Root<ProductVariant> variantRoot =
                    variantSubquery.from(ProductVariant.class);

            variantSubquery.select(cb.literal(1));

            variantSubquery.where(
                    cb.equal(
                            variantRoot.get("product").get("id"),
                            root.get("id")
                    ),
                    cb.isTrue(variantRoot.get("active")),
                    cb.like(
                            cb.lower(variantRoot.get("sku")),
                            pattern
                    )
            );

            Predicate skuMatch = cb.exists(variantSubquery);

            return cb.or(
                    nameMatch,
                    descriptionMatch,
                    keywordMatch,
                    skuMatch
            );
        };
    }

    public static Specification<Product> withFilters(
            ProductSearchInput input
    ) {
        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            // Somente produtos ativos
            predicates.add(cb.isTrue(root.get("active")));

            // Pesquisa por nome, descrição, keywords e SKU
            if (input.query() != null && !input.query().isBlank()) {

                String pattern = "%" + input.query().trim().toLowerCase() + "%";

                Predicate nameMatch = cb.like(
                        cb.lower(root.get("name")),
                        pattern
                );

                Predicate descriptionMatch = cb.like(
                        cb.lower(root.get("description")),
                        pattern
                );

                Subquery<Integer> keywordSubquery =
                        query.subquery(Integer.class);

                Root<ProductKeyword> keywordRoot =
                        keywordSubquery.from(ProductKeyword.class);

                keywordSubquery.select(cb.literal(1));

                keywordSubquery.where(
                        cb.equal(
                                keywordRoot.get("product").get("id"),
                                root.get("id")
                        ),
                        cb.like(
                                cb.lower(keywordRoot.get("keyword")),
                                pattern
                        )
                );

                Predicate keywordMatch = cb.exists(keywordSubquery);

                Subquery<Integer> variantSubquery =
                        query.subquery(Integer.class);

                Root<ProductVariant> variantRoot =
                        variantSubquery.from(ProductVariant.class);

                variantSubquery.select(cb.literal(1));

                variantSubquery.where(
                        cb.equal(
                                variantRoot.get("product").get("id"),
                                root.get("id")
                        ),
                        cb.isTrue(variantRoot.get("active")),
                        cb.like(
                                cb.lower(variantRoot.get("sku")),
                                pattern
                        )
                );

                Predicate skuMatch = cb.exists(variantSubquery);

                predicates.add(
                        cb.or(
                                nameMatch,
                                descriptionMatch,
                                keywordMatch,
                                skuMatch
                        )
                );
            }

            // Filtro por categoria
            if (input.categoryId() != null) {
                predicates.add(
                        cb.equal(
                                root.get("category").get("id"),
                                input.categoryId()
                        )
                );
            }

            // Filtros de preço pelas variantes
            if (input.minPrice() != null || input.maxPrice() != null) {

                Join<Product, ProductVariant> variantJoin =
                        root.join("productVariants", JoinType.INNER);

                predicates.add(
                        cb.isTrue(variantJoin.get("active"))
                );

                if (input.minPrice() != null) {
                    predicates.add(
                            cb.greaterThanOrEqualTo(
                                    variantJoin.get("price"),
                                    input.minPrice()
                            )
                    );
                }

                if (input.maxPrice() != null) {
                    predicates.add(
                            cb.lessThanOrEqualTo(
                                    variantJoin.get("price"),
                                    input.maxPrice()
                            )
                    );
                }

                query.distinct(true);
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
