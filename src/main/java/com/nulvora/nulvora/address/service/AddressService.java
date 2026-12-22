package com.nulvora.nulvora.address.service;

import com.nulvora.nulvora.address.dto.request.AddressRequest;
import com.nulvora.nulvora.address.dto.request.PutAddressRequest;
import com.nulvora.nulvora.address.dto.response.AddressResponse;
import com.nulvora.nulvora.address.entity.Address;
import com.nulvora.nulvora.address.mapper.AddressMapper;
import com.nulvora.nulvora.address.repository.AddressRepository;
import com.nulvora.nulvora.api.viaCep.client.ViaCepClient;
import com.nulvora.nulvora.api.viaCep.dto.ViaCepResponse;
import com.nulvora.nulvora.helper.GlobalHelperService;
import com.nulvora.nulvora.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AddressService {
    private final AddressRepository addressRepository;
    private final AddressMapper addressMapper;
    private final GlobalHelperService globalHelperService;
    private final ViaCepClient viaCepClient;


    // usar a api do viaCep para pegar informaçõe do endereço pelo cep
    public ViaCepResponse findAddressByZipCode(String zipCode) {
        String normalizedZipCode = normalizeZipCode(zipCode);

        if (!normalizedZipCode.matches("\\d{8}")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O CEP deve possuir 8 dígitos"
            );
        }

        ViaCepResponse response = viaCepClient.findByZipCode(normalizedZipCode);

        if (Boolean.TRUE.equals(response.error())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "CEP não encontrado"
            );
        }

        return response;
    }

    // get de todos os endereços do usuario logado
    public Page<AddressResponse> getMyAddress(Pageable pageable){
        return addressRepository.findByUserId(
                globalHelperService.getLoggedUser().getId(), pageable
        ).map(addressMapper::toAddressResponse);

    }

    // get de um endereço do usuario pelo id do endereço
    public AddressResponse getMyAddressById(Long addressId){
        return addressMapper.toAddressResponse(findAddressById(addressId));
    }

    // criar endereço
    public AddressResponse createAdress(AddressRequest request){
        User loggedUser = globalHelperService.getLoggedUser();

        // normalizar o cep
        String zipCode = normalizeZipCode(request.zipCode());

        // verifica se o usuario esta cadastrando um endereço duplicado
        if (addressRepository.existsByUserIdAndZipCodeAndStreetAndNumberAndComplement(
                loggedUser.getId(), zipCode, request.street(),
                request.number(), request.complement()
        )){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Endereço ja cadastrado"
            );
        }

        // cria o objeto
        Address address = addressMapper.toEntity(request);

        // se o complemento for null, coloca uma string vazia
        address.setComplement(
                request.complement() == null
                        ? ""
                        : request.complement()
        );

        // coloca o cep normalizado
        address.setZipCode(zipCode);

        // Define como padrão caso seja o primeiro endereço do usuário
        address.setDefaultAddress(!addressRepository.existsByUserId(loggedUser.getId()));

        // relaciona com o user logado
        address.setUser(loggedUser);

        return addressMapper.toAddressResponse(addressRepository.save(address));

    }

    // editar o endereço pelo id
    @Transactional
    public AddressResponse updateAddress(PutAddressRequest request, Long addressId) {
        Address address = findAddressById(addressId);

        // Guarda o estado original do endereço padrão
        boolean wasDefault = address.isDefaultAddress();

        // Atualiza somente os campos enviados
        addressMapper.updateEntity(request, address);

        // Normaliza os dados
        address.setZipCode(normalizeZipCode(address.getZipCode()));

        address.setComplement(
                address.getComplement() == null
                        ? ""
                        : address.getComplement().trim()
        );

        // Gerencia a alteração do endereço padrão
        if (request.defaultAddress() != null) {

            if (request.defaultAddress()) {

                // Remove o padrão dos outros endereços
                addressRepository.removeDefaultFromOthers(
                        address.getUser().getId(),
                        address.getId()
                );

                address.setDefaultAddress(true);

            } else if (wasDefault) {

                // Procura outro endereço para assumir como padrão
                addressRepository.findFirstByUserIdAndIdNotOrderByIdAsc(
                        address.getUser().getId(),
                        address.getId()
                ).ifPresentOrElse(
                        otherAddress -> {
                            otherAddress.setDefaultAddress(true);
                            address.setDefaultAddress(false);
                        },
                        // Se for o único endereço, mantém como padrão
                        () -> address.setDefaultAddress(true)
                );
            }
        }

        // Verifica duplicidade, ignorando o próprio endereço
        if (addressRepository.existsByUserIdAndZipCodeAndStreetAndNumberAndComplementAndIdNot(
                address.getUser().getId(),
                address.getZipCode(),
                address.getStreet(),
                address.getNumber(),
                address.getComplement(),
                address.getId()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Já existe um endereço com esses dados"
            );
        }

        return addressMapper.toAddressResponse(addressRepository.save(address));
    }


    // normalizar o cep
    private String normalizeZipCode(String zipCode) {
        return zipCode.replaceAll("\\D", "");
    }


    private Address findAddressById(Long addressId){
        Long userId = globalHelperService.getLoggedUser().getId();
        return addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Endereço não encontrado"
                ));

    }
}
