package com.shop.product.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.shop.product.domain.Product;
import com.shop.product.domain.ProductCategory;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class ApiDtos {

    private ApiDtos() {
    }

    public record ProductResponse(Long id, String sku, String name, String description,
                                  BigDecimal unitPrice, String imageUrl, boolean active,
                                  int unitsInStock, Instant dateCreated, Instant lastUpdated) {

        public static ProductResponse from(Product p) {
            return new ProductResponse(p.getId(), p.getSku(), p.getName(), p.getDescription(),
                    p.getUnitPrice(), p.getImageUrl(), p.isActive(), p.getUnitsInStock(),
                    p.getDateCreated(), p.getLastUpdated());
        }
    }

    public record CategoryResponse(Long id, String categoryName) {

        public static CategoryResponse from(ProductCategory c) {
            return new CategoryResponse(c.getId(), c.getCategoryName());
        }
    }

    public record PageInfo(int size, long totalElements, int totalPages, int number) {
    }

    // The same JSON shape the monolith (Spring Data REST) returned, so Angular keeps working.
    public record ProductsEmbedded(List<ProductResponse> products) {
    }

    public record ProductPage(@JsonProperty("_embedded") ProductsEmbedded embedded, PageInfo page) {

        public static ProductPage of(Page<Product> result) {
            List<ProductResponse> items = result.getContent().stream().map(ProductResponse::from).toList();
            return new ProductPage(new ProductsEmbedded(items),
                    new PageInfo(result.getSize(), result.getTotalElements(),
                            result.getTotalPages(), result.getNumber()));
        }
    }

    public record CategoriesEmbedded(List<CategoryResponse> productCategory) {
    }

    public record CategoryList(@JsonProperty("_embedded") CategoriesEmbedded embedded) {
    }
}