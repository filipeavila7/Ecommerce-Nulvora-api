package com.nulvora.nulvora.review.dto.request;

import jakarta.validation.constraints.*;

import java.util.List;

public record ReviewRequest(

        @NotNull(message = "A avaliação é obrigatória.")
        @Min(value = 1, message = "A avaliação mínima é 1.")
        @Max(value = 5, message = "A avaliação máxima é 5.")
        Integer rating,

        @NotBlank(message = "O comentário é obrigatório.")
        @Size(
                min = 10,
                max = 1000,
                message = "O comentário deve ter entre 10 e 1000 caracteres."
        )
        String comment,


        List<String> imagesUrls

) {}