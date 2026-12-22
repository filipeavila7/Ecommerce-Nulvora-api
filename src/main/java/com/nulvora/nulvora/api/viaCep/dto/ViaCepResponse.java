package com.nulvora.nulvora.api.viaCep.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ViaCepResponse(
        String cep,
        String logradouro,
        String complemento,
        String bairro,
        String localidade,
        String uf,

        @JsonProperty("erro")
        Boolean error
) {
}
