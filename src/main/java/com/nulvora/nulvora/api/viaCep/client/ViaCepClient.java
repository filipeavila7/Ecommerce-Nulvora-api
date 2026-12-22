package com.nulvora.nulvora.api.viaCep.client;


import com.nulvora.nulvora.api.viaCep.dto.ViaCepResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "viaCepClient",
        url = "https://viacep.com.br/ws"
)
public interface ViaCepClient {

    @GetMapping("/{cep}/json/")
    ViaCepResponse findByZipCode(@PathVariable("cep") String cep);

}