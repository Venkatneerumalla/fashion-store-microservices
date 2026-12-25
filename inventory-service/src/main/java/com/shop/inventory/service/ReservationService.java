package com.shop.inventory.service;

import com.shop.inventory.domain.ProcessedEvent;
import com.shop.inventory.domain.ReservationStatus;
import com.shop.inventory.domain.Stock;
import com.shop.inventory.domain.StockReservation;
import com.shop.inventory.event.InventoryFailedEvent;
import com.shop.inventory.event.InventoryReservedEvent;
import com.shop.inventory.event.OrderCreatedEvent;
import com.shop.inventory.outbox.OutboxService;
import com.shop.inventory.repository.ProcessedEventRepository;
import com.shop.inventory.repository.StockRepository;
import com.shop.inventory.repository.StockReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ProcessedEventRepository processed;
    private final StockRepository stocks;
    private final StockReservationRepository reservations;
    private final OutboxService outbox;

    // Everything below happens in one database transaction: the duplicate check, the stock change
    // and the outgoing event are saved together or not at all.
    @Transactional
    public void reserve(OrderCreatedEvent event) {
        if (processed.existsById(event.eventId())) {
            log.info("Duplicate event {} for order {} ignored", event.eventId(), event.orderId());
            return;
        }
        processed.saveAndFlush(new ProcessedEvent(event.eventId()));

        // Sorted by product id, and merged in case a product appears twice.
        Map<Long, Integer> wanted = new TreeMap<>();
        event.items().forEach(i -> wanted.merge(i.productId(), i.quantity(), Integer::sum));

        Map<Long, Stock> stockById = stocks.findAllForUpdate(wanted.keySet()).stream()
                .collect(Collectors.toMap(Stock::getProductId, Function.identity()));

        String failure = null;
        for (Map.Entry<Long, Integer> entry : wanted.entrySet()) {
            Stock stock = stockById.get(entry.getKey());
            if (stock == null) {
                failure = "UNKNOWN_PRODUCT:" + entry.getKey();
                break;
            }
            if (stock.getAvailableQuantity() < entry.getValue()) {
                failure = "INSUFFICIENT_STOCK:" + entry.getKey();
                break;
            }
        }

        if (failure != null) {
            String id = UUID.randomUUID().toString();
            outbox.record(id, String.valueOf(event.orderId()), "InventoryFailed", "inventory.failed",
                    new InventoryFailedEvent(id, event.orderId(), event.orderTrackingNumber(),
                            event.customerEmail(), failure, Instant.now()));
            log.info("Order {} rejected: {}", event.orderId(), failure);
            return;
        }

        for (Map.Entry<Long, Integer> entry : wanted.entrySet()) {
            Stock stock = stockById.get(entry.getKey());
            stock.setAvailableQuantity(stock.getAvailableQuantity() - entry.getValue());

            StockReservation reservation = new StockReservation();
            reservation.setOrderId(event.orderId());
            reservation.setProductId(entry.getKey());
            reservation.setQuantity(entry.getValue());
            reservation.setStatus(ReservationStatus.RESERVED);
            reservations.save(reservation);
        }

        String id = UUID.randomUUID().toString();
        List<InventoryReservedEvent.Item> items = wanted.entrySet().stream()
                .map(e -> new InventoryReservedEvent.Item(e.getKey(), e.getValue()))
                .toList();
        outbox.record(id, String.valueOf(event.orderId()), "InventoryReserved", "inventory.reserved",
                new InventoryReservedEvent(id, event.orderId(), event.orderTrackingNumber(),
                        event.customerEmail(), event.totalPrice(), items, Instant.now()));
        log.info("Reserved stock for order {} ({} products)", event.orderId(), items.size());
    }
}