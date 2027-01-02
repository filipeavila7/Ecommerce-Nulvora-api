package com.nulvora.nulvora.cartItens.controller;

import com.nulvora.nulvora.cartItens.dto.request.CartItemRequest;
import com.nulvora.nulvora.cartItens.dto.request.CartItemSelectionRequest;
import com.nulvora.nulvora.cartItens.dto.request.CartItemUpdateRequest;
import com.nulvora.nulvora.cartItens.dto.response.CartItemPostResponse;
import com.nulvora.nulvora.cartItens.dto.response.CartItemResponse;
import com.nulvora.nulvora.cartItens.service.CartItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart-item")
@RequiredArgsConstructor
public class CartItemController {

    private final CartItemService cartItemService;

    // ver os itens no carrinho
    @GetMapping()
    public ResponseEntity<Page<CartItemResponse>> getMyCartItems(
            Pageable pageable
    ) {
        return ResponseEntity.ok(cartItemService.getMyCartItems(pageable));
    }

    // atualizar item selecionado
    @PatchMapping("/items/{cartItemId}/selection")
    public ResponseEntity<Void> updateSelection(
            @PathVariable Long cartItemId,
            @RequestBody @Valid CartItemSelectionRequest request
    ) {
        cartItemService.updateSelection(cartItemId, request);
        return ResponseEntity.noContent().build();
    }

    // adicionar itens ao carrinho
    @PostMapping()
    public ResponseEntity<CartItemPostResponse> addItemsInCart(
            @RequestBody @Valid CartItemRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cartItemService.addItensInCart(request));
    }

    @DeleteMapping("/items/{cartItemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItemInCart(@PathVariable Long cartItemId) {
        cartItemService.deleteItemInCart(cartItemId);
    }

    @GetMapping("/items/quantity")
    public ResponseEntity<Integer> countCartItemsQuantity() {
        return ResponseEntity.ok(cartItemService.countCartItensQuantity());
    }

    @PatchMapping("/selection")
    public ResponseEntity<Void> updateAllSelection(
            @RequestBody @Valid CartItemSelectionRequest request
    ) {
        cartItemService.updateAllSelection(request.selected());
        return ResponseEntity.noContent().build();
    }

    // atualizar quantidade de itens no carrinho
    @PatchMapping("/{cartItemId}")
    public ResponseEntity<CartItemPostResponse> updateCartItemQuantity(
            @PathVariable Long cartItemId,
            @RequestBody @Valid CartItemUpdateRequest request
    ) {
        return ResponseEntity.ok(
                cartItemService.updateCartItemQuantity(request, cartItemId)
        );
    }


}
