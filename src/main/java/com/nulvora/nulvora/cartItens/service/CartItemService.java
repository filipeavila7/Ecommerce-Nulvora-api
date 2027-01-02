package com.nulvora.nulvora.cartItens.service;


import com.nulvora.nulvora.cart.entity.Cart;
import com.nulvora.nulvora.cart.repository.CartRepository;
import com.nulvora.nulvora.cartItens.dto.request.CartItemRequest;
import com.nulvora.nulvora.cartItens.dto.request.CartItemSelectionRequest;
import com.nulvora.nulvora.cartItens.dto.request.CartItemUpdateRequest;
import com.nulvora.nulvora.cartItens.dto.response.CartItemPostResponse;
import com.nulvora.nulvora.cartItens.dto.response.CartItemResponse;
import com.nulvora.nulvora.cartItens.dto.response.CartItemUnavailableReason;
import com.nulvora.nulvora.cartItens.entity.CartItem;
import com.nulvora.nulvora.cartItens.mapper.CartItemMapper;
import com.nulvora.nulvora.cartItens.repository.CartItemRepository;
import com.nulvora.nulvora.checkout.dto.response.CheckoutItemResponse;
import com.nulvora.nulvora.helper.GlobalHelperService;
import com.nulvora.nulvora.productImg.entity.ProductImg;
import com.nulvora.nulvora.productVariant.dto.response.ProductVariantCartResponse;
import com.nulvora.nulvora.productVariant.entity.ProductVariant;
import com.nulvora.nulvora.productVariant.mapper.ProductVariantMapper;
import com.nulvora.nulvora.productVariant.repository.ProductVariantRepository;
import com.nulvora.nulvora.promotionProduct.entity.PromotionProduct;
import com.nulvora.nulvora.promotionProduct.repository.PromotionProductRepository;
import com.nulvora.nulvora.promotionProduct.service.PromotionProductService;
import com.nulvora.nulvora.promotions.entity.Promotion;
import com.nulvora.nulvora.promotions.service.PromotionService;
import com.nulvora.nulvora.upload.utils.MediaUtils;
import com.nulvora.nulvora.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;


@Service
@RequiredArgsConstructor
public class CartItemService {
    private final CartItemRepository cartItemRepository;
    private final CartRepository cartRepository;
    private final ProductVariantRepository productVariantRepository;
    private final GlobalHelperService globalHelperService;
    private final CartItemMapper cartItemMapper;
    private final ProductVariantMapper productVariantMapper;
    private final PromotionProductService promotionProductService;
    private final PromotionProductRepository promotionProductRepository;
    private final PromotionService promotionService;


    // adcioanar itens no carrinho
    @Transactional
    public CartItemPostResponse addItensInCart(CartItemRequest request){
        User loggedUser = globalHelperService.getLoggedUser();

        // pega o carrinho do usuario
        Cart cart = cartRepository.findByUserId(loggedUser.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Carrinho não encontrado"));


        // procura a variante que vai ser adcionada
        ProductVariant productVariant = productVariantRepository.findByIdAndActiveTrue(request.productVariantId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Produto não encontrado"));


        // Procura o item no carrinho ou cria um novo
        CartItem cartItem = cartItemRepository
                .findByCartIdAndProductVariantId(cart.getId(), productVariant.getId())
                .orElseGet(() -> {
                    CartItem newItem = new CartItem();
                    newItem.setCart(cart);
                    newItem.setProductVariant(productVariant);
                    newItem.setQuantity(0);
                    return newItem;
                });

        int newQuantity = cartItem.getQuantity() + request.quantity();

        if (newQuantity > productVariant.getStockQuantity()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Quantidade solicitada maior que o estoque disponível."
            );
        }

        // Atualiza a quantidade
        cartItem.setQuantity(newQuantity);

        // calcula o subtotal com o preço atual do produto
        BigDecimal subTotal = productVariant.getPrice()
                .multiply(BigDecimal.valueOf(newQuantity));


        return cartItemMapper.toResponse(cartItemRepository.save(cartItem), subTotal);
    }


    // get de todos os itens do carrinho
    public Page<CartItemResponse> getMyCartItems(Pageable pageable){
        User loggedUser = globalHelperService.getLoggedUser();

        // pega o carrinho do usuario
        Cart cart = cartRepository.findByUserId(loggedUser.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Carrinho não encontrado"));

        // pega todos os itens paginados
        Page<CartItem> cartItens = cartItemRepository.findByCartId(cart.getId(), pageable);

        // percorre eles
        return cartItens.map(item -> {
            // pega a variante
            ProductVariant variant = item.getProductVariant();

            CheckoutItemResponse calculated = calculateCartItem(item);


            // caso a variante esteja inativa mas ainda dentro do carrinho ou não tenha estoque o suficiente
            CartItemUnavailableReason reason = checkAvailability(item);

            boolean available = reason == null;

            ProductVariantCartResponse productVariantCartResponse = new ProductVariantCartResponse(
                    variant.getId(),
                    variant.getProduct().getName(),
                    variant.getName(),
                    calculated.originalPrice(),
                    calculated.finalPrice(),
                    getPrimaryImage(variant.getProductImgs())

            );

            // monta o dto
            return new CartItemResponse(
                    item.getId(),
                    productVariantCartResponse,
                    item.getQuantity(),
                    calculated.originalSubtotal(),
                    calculated.subtotal(),
                    available,
                    reason,
                    item.isSelected()
            );

        });
    }



    private CheckoutItemResponse calculateCartItem(CartItem cartItem) {

        // procura a variante
        ProductVariant productVariant = productVariantRepository
                .findByIdAndActiveTrue(cartItem.getProductVariant().getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Variante não encontrada ou inativa."
                ));

        BigDecimal originalPrice = productVariant.getPrice(); // preço original da variante

        // valores iniciais
        BigDecimal finalPrice = originalPrice;

        BigDecimal totalDiscount = BigDecimal.ZERO;

        // caso tenha promoção
        if (promotionProductService.hasPromotion(productVariant.getProduct())) {

            PromotionProduct promotionProduct = promotionProductRepository
                    .findByProduct(productVariant.getProduct())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Promoção do produto não encontrada."
                    ));

            // pega a promoçao
            Promotion promotion = promotionProduct.getPromotion();

            // caso seja válida
            if (promotionService.isValidPromotion(promotion.getId())) {

                // calcula o desconto
                BigDecimal discount = promotionService.calculatePromotionDiscount(
                        originalPrice,
                        promotion.getDiscountValue()
                );

                // define o preço final
                finalPrice = originalPrice.subtract(discount);

                // pega o valor total do desconto
                totalDiscount = discount.multiply(
                        BigDecimal.valueOf(cartItem.getQuantity())
                );
            }
        }

        // calcula o subotal original
        BigDecimal originalSubtotal = originalPrice.multiply(
                BigDecimal.valueOf(cartItem.getQuantity())
        );

        // calcula o subotal original
        BigDecimal subtotal = finalPrice.multiply(
                BigDecimal.valueOf(cartItem.getQuantity())
        );

        // retorna o dto de item
        return new CheckoutItemResponse(
                productVariant.getId(),
                cartItem.getQuantity(),
                originalPrice,
                finalPrice,
                originalSubtotal,
                subtotal,
                totalDiscount
        );
    }

    // remover um item do carrinho
    public void deleteItemInCart(Long cartItemId){
        User loggedUser = globalHelperService.getLoggedUser();

        // pega o carrinho do usuario
        Cart cart = cartRepository.findByUserId(loggedUser.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Carrinho não encontrado"));

        // acha a relação
        CartItem cartItem = cartItemRepository.findByIdAndCartId(cartItemId, cart.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Item não encontrado"));

        cartItemRepository.delete(cartItem);
    }

    // selecionar ou tirar item dos selecionados
    @Transactional
    public void updateSelection(Long cartItemId, CartItemSelectionRequest request) {
        User loggedUser = globalHelperService.getLoggedUser();

        // pega o carrinho do usuario
        Cart cart = cartRepository.findByUserId(loggedUser.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Carrinho não encontrado"));

        // acha a relação
        CartItem cartItem = cartItemRepository.findByIdAndCartId(cartItemId, cart.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Item não encontrado"));

        // altera o selecionado
        cartItem.setSelected(request.selected());

        cartItemRepository.save(cartItem);
    }

    @Transactional
    public void updateAllSelection(boolean selected) {
        User loggedUser = globalHelperService.getLoggedUser();

        Cart cart = cartRepository.findByUserId(loggedUser.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Carrinho não encontrado"
                ));

        cartItemRepository.updateSelectionByCartId(cart.getId(), selected);
    }


    // adiconar ou remover quantidade de variantes dentro do carrinho
    @Transactional
    public CartItemPostResponse updateCartItemQuantity(CartItemUpdateRequest request, Long cartItemId){
        User loggedUser = globalHelperService.getLoggedUser();

        // pega o carrinho do usuario
        Cart cart = cartRepository.findByUserId(loggedUser.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Carrinho não encontrado"));

        // acha a relação
        CartItem cartItem = cartItemRepository.findByIdAndCartId(cartItemId, cart.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Item não encontrado"));

        // pega a variante
        ProductVariant productVariant = productVariantRepository.
                findByIdAndActiveTrue(cartItem.getProductVariant().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Variante não encontrada"));

        // caso a quantidade seja maior do que a do estoque disponível da variante
        if (request.quantity() > productVariant.getStockQuantity()){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Estoque insuficiente");
        }

        // seta a nova quantidade
        cartItem.setQuantity(request.quantity());

        // calcula subtotal
        BigDecimal subtotal = productVariant.getPrice()
                .multiply(BigDecimal.valueOf(cartItem.getQuantity()));

        return cartItemMapper.toResponse(cartItem, subtotal);

    }

    // contar quantidade de itens dentro do carrinho
    public Integer countCartItensQuantity(){
        User loggedUser = globalHelperService.getLoggedUser();

        // pega o carrinho do usuario
        Cart cart = cartRepository.findByUserId(loggedUser.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Carrinho não encontrado"));

        return cartItemRepository.countTotalItemsByCartId(cart.getId());
    }


    // checa se variante esta inativa ou não tenha estoque o suficiente mas ainda esta dentro do carrinho
    private CartItemUnavailableReason checkAvailability(CartItem cartItem) {
        ProductVariant variant = cartItem.getProductVariant();

        if (!variant.isActive()) {

            return CartItemUnavailableReason.INACTIVE;

        }

        if (variant.getStockQuantity() < cartItem.getQuantity()) {

            return CartItemUnavailableReason.OUT_OF_STOCK;
        }

        return null;
    }


    // pegar so a foto primary das listas de imagens do produto
    private String getPrimaryImage(List<ProductImg> productImgs) {
        return productImgs.stream()
                .filter(ProductImg::isPrimary)
                .map(ProductImg::getImageUrl)
                .findFirst()
                .map(MediaUtils::toPublicUrl)
                .orElse(null);
    }

}
