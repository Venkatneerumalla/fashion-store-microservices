package com.shop.order.dto;

import com.shop.order.domain.Order;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public final class CheckoutDtos {

    private CheckoutDtos() {
    }

    public record CustomerDto(
            @NotBlank @Size(max = 100) String firstName,
            @NotBlank @Size(max = 100) String lastName,
            @NotBlank @Email @Size(max = 150) String email) {
    }

    public record AddressDto(
            @NotBlank @Size(max = 200) String street,
            @NotBlank @Size(max = 100) String city,
            @NotBlank @Size(max = 100) String state,
            @NotBlank @Size(max = 100) String country,
            @NotBlank @Size(max = 20) String zipCode) {
    }

    // Only the product id and the quantity count. Any price sent by the client is ignored.
    public record ItemDto(
            @NotNull Long productId,
            @Min(1) @Max(99) int quantity) {
    }

    public record CheckoutRequest(
            @NotNull @Valid CustomerDto customer,
            @NotNull @Valid AddressDto shippingAddress,
            @NotNull @Valid AddressDto billingAddress,
            @NotEmpty @Size(max = 50) @Valid List<ItemDto> orderItems) {
    }

    public record ItemResponse(Long productId, String name, BigDecimal unitPrice, int quantity) {
    }

    public record CheckoutResponse(String orderTrackingNumber, String status, int totalQuantity,
                                   BigDecimal totalPrice, List<ItemResponse> items) {

        public static CheckoutResponse from(Order o) {
            return new CheckoutResponse(o.getOrderTrackingNumber(), o.getStatus().name(),
                    o.getTotalQuantity(), o.getTotalPrice(),
                    o.getItems().stream()
                            .map(i -> new ItemResponse(i.getProductId(), i.getProductName(),
                                    i.getUnitPrice(), i.getQuantity()))
                            .toList());
        }
    }
}