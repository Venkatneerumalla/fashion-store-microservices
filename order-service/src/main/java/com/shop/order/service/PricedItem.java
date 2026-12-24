package com.shop.order.service;

import com.shop.order.client.ProductInfo;

public record PricedItem(ProductInfo product, int quantity) {
}
