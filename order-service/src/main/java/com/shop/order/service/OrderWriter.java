package com.shop.order.service;

import com.shop.order.domain.Address;
import com.shop.order.domain.Customer;
import com.shop.order.domain.Order;
import com.shop.order.domain.OrderItem;
import com.shop.order.domain.OrderStatus;
import com.shop.order.dto.CheckoutDtos.AddressDto;
import com.shop.order.dto.CheckoutDtos.CheckoutRequest;
import com.shop.order.dto.CheckoutDtos.CheckoutResponse;
import com.shop.order.outbox.OutboxService;
import com.shop.order.repository.CustomerRepository;
import com.shop.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OrderWriter {

    private final OrderRepository orders;
    private final CustomerRepository customers;
    private final OutboxService outbox;

    @Transactional
    public CheckoutResponse placeOrder(CheckoutRequest request, List<PricedItem> pricedItems) {
        String email = request.customer().email().trim().toLowerCase();
        Customer customer = customers.findByEmail(email).orElseGet(Customer::new);
        customer.setFirstName(request.customer().firstName().trim());
        customer.setLastName(request.customer().lastName().trim());
        customer.setEmail(email);
        customer = customers.save(customer);

        Order order = new Order();
        order.setOrderTrackingNumber(UUID.randomUUID().toString());
        order.setStatus(OrderStatus.PENDING);
        order.setCustomer(customer);
        order.setShippingAddress(toAddress(request.shippingAddress()));
        order.setBillingAddress(toAddress(request.billingAddress()));

        int totalQuantity = 0;
        BigDecimal totalPrice = BigDecimal.ZERO;
        for (PricedItem priced : pricedItems) {
            OrderItem item = new OrderItem();
            item.setProductId(priced.product().id());
            item.setProductName(priced.product().name());
            item.setImageUrl(priced.product().imageUrl());
            item.setUnitPrice(priced.product().unitPrice());
            item.setQuantity(priced.quantity());
            order.addItem(item);
            totalQuantity += priced.quantity();
            totalPrice = totalPrice.add(priced.product().unitPrice().multiply(BigDecimal.valueOf(priced.quantity())));
        }
        order.setTotalQuantity(totalQuantity);
        order.setTotalPrice(totalPrice);

        Order saved = orders.save(order);
        outbox.recordOrderCreated(saved);   // same transaction: the order and its event are saved together
        return CheckoutResponse.from(saved);
    }

    private Address toAddress(AddressDto dto) {
        return new Address(dto.street().trim(), dto.city().trim(), dto.state().trim(),
                dto.country().trim(), dto.zipCode().trim());
    }
}