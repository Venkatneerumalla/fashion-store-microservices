package com.shop.inventory.service;

import com.shop.inventory.domain.ProcessedEvent;
import com.shop.inventory.domain.ReservationStatus;
import com.shop.inventory.domain.Stock;
import com.shop.inventory.domain.StockReservation;
import com.shop.inventory.event.PaymentFailedEvent;
import com.shop.inventory.repository.ProcessedEventRepository;
import com.shop.inventory.repository.StockRepository;
import com.shop.inventory.repository.StockReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReleaseService {

    private final ProcessedEventRepository processed;
    private final StockReservationRepository reservations;
    private final StockRepository stocks;

    // Compensation: undo the reservation of an order whose payment failed.
    @Transactional
    public void release(PaymentFailedEvent event) {
        if (processed.existsById(event.eventId())) {
            log.info("Duplicate event {} for order {} ignored", event.eventId(), event.orderId());
            return;
        }
        processed.saveAndFlush(new ProcessedEvent(event.eventId()));

        // Only reservations that are still RESERVED are returned, so a second release changes nothing.
        List<StockReservation> toRelease = reservations.findByOrderId(event.orderId()).stream()
                .filter(r -> r.getStatus() == ReservationStatus.RESERVED)
                .toList();
        if (toRelease.isEmpty()) {
            log.info("Nothing to release for order {}", event.orderId());
            return;
        }

        Set<Long> productIds = toRelease.stream().map(StockReservation::getProductId).collect(Collectors.toSet());
        Map<Long, Stock> stockById = stocks.findAllForUpdate(productIds).stream()
                .collect(Collectors.toMap(Stock::getProductId, Function.identity()));

        for (StockReservation reservation : toRelease) {
            Stock stock = stockById.get(reservation.getProductId());
            stock.setAvailableQuantity(stock.getAvailableQuantity() + reservation.getQuantity());
            reservation.setStatus(ReservationStatus.RELEASED);
        }
        log.info("Released stock for order {} (payment failed: {})", event.orderId(), event.reason());
    }
}