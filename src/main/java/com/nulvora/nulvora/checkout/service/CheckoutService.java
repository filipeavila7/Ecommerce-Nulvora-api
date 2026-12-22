package com.nulvora.nulvora.checkout.service;

import com.nulvora.nulvora.api.melhorEnvio.config.ShippingService;
import com.nulvora.nulvora.api.melhorEnvio.dto.ShippingOptionResponse;
import com.nulvora.nulvora.checkout.dto.request.CheckoutItemRequest;
import com.nulvora.nulvora.checkout.dto.request.CheckoutRequest;
import com.nulvora.nulvora.checkout.dto.response.CheckoutItemResponse;
import com.nulvora.nulvora.checkout.dto.response.CheckoutResponse;
import com.nulvora.nulvora.coupon.entity.Coupon;
import com.nulvora.nulvora.coupon.repository.CouponRepository;
import com.nulvora.nulvora.productVariant.entity.ProductVariant;
import com.nulvora.nulvora.productVariant.repository.ProductVariantRepository;
import com.nulvora.nulvora.promotionProduct.entity.PromotionProduct;
import com.nulvora.nulvora.promotionProduct.repository.PromotionProductRepository;
import com.nulvora.nulvora.promotionProduct.service.PromotionProductService;
import com.nulvora.nulvora.promotions.entity.Promotion;
import com.nulvora.nulvora.promotions.service.PromotionService;
import com.nulvora.nulvora.userCoupon.entity.UserCoupon;
import com.nulvora.nulvora.userCoupon.service.UserCouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CheckoutService {

    private final ProductVariantRepository productVariantRepository;
    private final PromotionProductService promotionProductService;
    private final PromotionProductRepository promotionProductRepository;
    private final PromotionService promotionService;
    private final ShippingService shippingService;
    private final CouponRepository couponRepository;
    private final UserCouponService userCouponService;

    // valor fixo de frete por enquanto
    // TODO - calcular o valor do frete pela api
    private static final BigDecimal SHIPPING_COST = BigDecimal.TEN;

    // checkout antes de criar o produto
    public CheckoutResponse preview(CheckoutRequest request) {

        if (request.items() == null || request.items().isEmpty()) {
            throw new IllegalArgumentException("O checkout precisa ter pelo menos um item.");
        }

        // valores iniciais
        List<CheckoutItemResponse> items = new ArrayList<>();

        BigDecimal originalSubtotal = BigDecimal.ZERO;
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal promotionDiscount = BigDecimal.ZERO;

        // percorre os itens
        for (CheckoutItemRequest itemRequest : request.items()) {

            // calcula
            CheckoutItemResponse item = calculateItem(itemRequest);

            items.add(item);

            // adiciona os valores dos itens aos iniciais
            originalSubtotal = originalSubtotal.add(item.originalSubtotal());
            subtotal = subtotal.add(item.subtotal());
            promotionDiscount = promotionDiscount.add(item.totalDiscount());
        }

        var shippingIformations = shippingService.calculateShipping(subtotal);

        // calcula o desconto do cupom caso tenha aplicado
        BigDecimal couponDiscount = calculateCoupon(
                subtotal,
                shippingIformations.shipping().price(),
                request.couponCode()
        );

        // calcula o total
        BigDecimal total = subtotal
                .add(shippingIformations.shipping().price())
                .subtract(couponDiscount);

        // monta o dto
        return new CheckoutResponse(
                items,
                originalSubtotal,
                promotionDiscount,
                subtotal,
                couponDiscount,
                shippingIformations.shipping().price(),
                total,
                shippingIformations
        );
    }

    private CheckoutItemResponse calculateItem(CheckoutItemRequest request) {

        if (request.quantity() == null || request.quantity() <= 0) {
            throw new IllegalArgumentException("A quantidade do produto deve ser maior que zero.");
        }

        // procura a variante
        ProductVariant productVariant = productVariantRepository
                .findByIdAndActiveTrue(request.productVariantId())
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
                        BigDecimal.valueOf(request.quantity())
                );
            }
        }

        // calcula o subotal original
        BigDecimal originalSubtotal = originalPrice.multiply(
                BigDecimal.valueOf(request.quantity())
        );

        // calcula o subotal final
        BigDecimal subtotal = finalPrice.multiply(
                BigDecimal.valueOf(request.quantity())
        );

        // retorna o dto de item
        return new CheckoutItemResponse(
                productVariant.getId(),
                request.quantity(),
                originalPrice,
                finalPrice,
                originalSubtotal,
                subtotal,
                totalDiscount
        );
    }

    // calcular cupom
    private BigDecimal calculateCoupon(
            BigDecimal subtotal,
            BigDecimal shippingCost,
            String couponCode
    ) {

        if (couponCode == null || couponCode.isBlank()) {
            return BigDecimal.ZERO;
        }

        // pega o cupom pelo código
        Coupon coupon = couponRepository.findByCode(couponCode)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cupom não encontrado."
                ));

        // valida a aplicação do cupom
        validateCouponApplication(coupon, subtotal);

        // caso para o tipo do cupom
        BigDecimal baseValue = switch (coupon.getCouponType()) {
            case ORDER -> subtotal; // se for order calcula pelo subtotal como base
            case SHIPPING -> shippingCost; // se for de frete calcula pelo valor do frete como base
        };

        // retorna o valor calculado
        return calculateDiscount(baseValue, coupon);
    }

    // validar aplicação do cupom
    private void validateCouponApplication(Coupon coupon, BigDecimal subtotal) {

        // valida o cupom
        UserCoupon userCoupon = userCouponService.validateUseCoupon(coupon.getId());

        // valida valor mínimo para usar o cupom
        if (coupon.getMinOrderValue() != null
                && subtotal.compareTo(coupon.getMinOrderValue()) < 0) {

            throw new IllegalArgumentException(
                    "O valor mínimo para utilizar esse cupom não foi atingido."
            );
        }

        // caso os usos do cupom tenha excedido o limite
        if (userCoupon.getUsageCount()!= null
                && userCoupon.getUsageCount() >= userCoupon.getUsageLimit()) {

            throw new IllegalArgumentException(
                    "Esse cupom atingiu o limite de utilizações."
            );
        }
    }

    // calcular desconto do cupom
    private BigDecimal calculateDiscount(
            BigDecimal baseValue,
            Coupon coupon
    ) {


        return switch (coupon.getDiscountType()) {

            // caso seja porcentagem
            case PERCENTAGE -> baseValue
                    .multiply(coupon.getDiscountValue())
                    .divide(
                            BigDecimal.valueOf(100),
                            2,
                            RoundingMode.HALF_UP
                    );

            // caso seja fixo
            case FIXED_AMOUNT -> coupon.getDiscountValue()
                    .min(baseValue);
        };
    }
}