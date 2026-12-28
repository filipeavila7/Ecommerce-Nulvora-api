package com.nulvora.nulvora.category.service;


import com.nulvora.nulvora.category.dto.response.CategorySearchResult;
import com.nulvora.nulvora.category.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryToolService {

    private final CategoryRepository categoryRepository;

    @Tool(
            name = "getProductCategories",
            description = """
            Consulta as categorias disponíveis na loja.
            Utilize esta ferramenta quando precisar identificar
            a categoria adequada para uma pesquisa de produtos.
            """
    )
    public List<CategorySearchResult> getProductCategories() {

        return categoryRepository.findAll()
                .stream()
                .map(category -> new CategorySearchResult(
                        category.getId(),
                        category.getName()
                ))
                .toList();
    }
}
