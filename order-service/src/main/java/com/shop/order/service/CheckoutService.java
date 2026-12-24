package com.shop.order.service;

import com.shop.order.client.ProductInfo;
import com.shop.order.dto.CheckoutDtos.CheckoutRequest;
import com.shop.order.dto.CheckoutDtos.CheckoutResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private final ProductCatalog catalog;
    private final OrderWriter writer;

    // No @Transactional here: the remote price lookups must not hold a database connection.
    public CheckoutResponse checkout(CheckoutRequest request) {
        Map<Long, Integer> quantities = new LinkedHashMap<>();
        request.orderItems().forEach(i -> quantities.merge(i.productId(), i.quantity(), Integer::sum));

        List<PricedItem> priced = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : quantities.entrySet()) {
            ProductInfo product = catalog.fetch(entry.getKey());
            priced.add(new PricedItem(product, entry.getValue()));
        }
        return writer.placeOrder(request, priced);
    }
}