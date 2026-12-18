package com.shop.product.service;

import com.shop.product.dto.ApiDtos.CategoriesEmbedded;
import com.shop.product.dto.ApiDtos.CategoryList;
import com.shop.product.dto.ApiDtos.CategoryResponse;
import com.shop.product.dto.ApiDtos.ProductPage;
import com.shop.product.dto.ApiDtos.ProductResponse;
import com.shop.product.repository.ProductCategoryRepository;
import com.shop.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CatalogService {

    private final ProductRepository products;
    private final ProductCategoryRepository categories;

    public CategoryList listCategories() {
        return new CategoryList(new CategoriesEmbedded(
                categories.findAll(Sort.by("id")).stream().map(CategoryResponse::from).toList()));
    }

    public ProductPage listProducts(int page, int size) {
        return ProductPage.of(products.findByActiveTrue(pageable(page, size)));
    }

    public ProductPage byCategory(Long categoryId, int page, int size) {
        return ProductPage.of(products.findByCategoryIdAndActiveTrue(categoryId, pageable(page, size)));
    }

    public ProductPage searchByName(String name, int page, int size) {
        return ProductPage.of(products.findByNameContainingIgnoreCaseAndActiveTrue(name.trim(), pageable(page, size)));
    }

    public ProductResponse getProduct(Long id) {
        return products.findByIdAndActiveTrue(id)
                .map(ProductResponse::from)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private Pageable pageable(int page, int size) {
        return PageRequest.of(page, size, Sort.by("id"));
    }
}