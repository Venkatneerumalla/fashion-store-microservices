package com.shop.order.web;

import com.shop.order.repository.OrderRepository;
import com.shop.order.service.OrderNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/checkout")
@RequiredArgsConstructor
public class OrderStatusController {

    private final OrderRepository orders;

    @GetMapping("/status/{trackingNumber}")
    public StatusResponse status(@PathVariable String trackingNumber) {
        return orders.findByOrderTrackingNumber(trackingNumber)
                .map(o -> new StatusResponse(o.getOrderTrackingNumber(), o.getStatus().name(),
                        o.getCancellationReason(), o.getTotalPrice()))
                .orElseThrow(() -> new OrderNotFoundException(trackingNumber));
    }

    public record StatusResponse(String orderTrackingNumber, String status,
                                 String cancellationReason, BigDecimal totalPrice) {
    }
}