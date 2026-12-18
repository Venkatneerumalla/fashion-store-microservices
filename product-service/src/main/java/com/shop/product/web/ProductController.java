package com.shop.product.web;

import com.shop.product.dto.ApiDtos.CategoryList;
import com.shop.product.dto.ApiDtos.ProductPage;
import com.shop.product.dto.ApiDtos.ProductResponse;
import com.shop.product.dto.UpdateProductRequest;
import com.shop.product.service.CatalogService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Validated
public class ProductController {

    private final CatalogService catalog;

    @GetMapping("/product-category")
    public CategoryList categories() {
        return catalog.listCategories();
    }

    @GetMapping("/products")
    public ProductPage products(@RequestParam(defaultValue = "0") @Min(0) int page,
                                @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return catalog.listProducts(page, size);
    }

    @GetMapping("/products/search/findByCategoryId")
    public ProductPage byCategory(@RequestParam("id") Long categoryId,
                                  @RequestParam(defaultValue = "0") @Min(0) int page,
                                  @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return catalog.byCategory(categoryId, page, size);
    }

    @GetMapping("/products/search/findByNameContaining")
    public ProductPage search(@RequestParam("name") @NotBlank @Size(max = 100) String name,
                              @RequestParam(defaultValue = "0") @Min(0) int page,
                              @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return catalog.searchByName(name, page, size);
    }

    @GetMapping("/products/{id}")
    public ProductResponse product(@PathVariable Long id) {
        return catalog.getProduct(id);
    }

    @PutMapping("/products/{id}")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody UpdateProductRequest request) {
        return catalog.updateProduct(id, request);
    }
}