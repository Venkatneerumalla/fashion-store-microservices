package com.shop.product.service;

import com.shop.product.domain.Product;
import com.shop.product.dto.ApiDtos.CategoriesEmbedded;
import com.shop.product.dto.ApiDtos.CategoryList;
import com.shop.product.dto.ApiDtos.CategoryResponse;
import com.shop.product.dto.ApiDtos.ProductPage;
import com.shop.product.dto.ApiDtos.ProductResponse;
import com.shop.product.dto.UpdateProductRequest;
import com.shop.product.repository.ProductCategoryRepository;
import com.shop.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CatalogService {

    private final ProductRepository products;
    private final ProductCategoryRepository categories;

    // The method body runs only on a cache miss, so the log line shows when MySQL is used.

    @Cacheable(cacheNames = "categories", key = "'all'")
    public CategoryList listCategories() {
        log.info("CACHE MISS: reading categories from MySQL");
        return new CategoryList(new CategoriesEmbedded(
                categories.findAll(Sort.by("id")).stream().map(CategoryResponse::from).toList()));
    }

    @Cacheable(cacheNames = "productPage", key = "'all:' + #page + ':' + #size")
    public ProductPage listProducts(int page, int size) {
        log.info("CACHE MISS: reading product list page {} from MySQL", page);
        return ProductPage.of(products.findByActiveTrue(pageable(page, size)));
    }

    @Cacheable(cacheNames = "productPage", key = "'cat:' + #categoryId + ':' + #page + ':' + #size")
    public ProductPage byCategory(Long categoryId, int page, int size) {
        log.info("CACHE MISS: reading category {} page {} from MySQL", categoryId, page);
        return ProductPage.of(products.findByCategoryIdAndActiveTrue(categoryId, pageable(page, size)));
    }

    @Cacheable(cacheNames = "productPage", key = "'q:' + #name.trim().toLowerCase() + ':' + #page + ':' + #size")
    public ProductPage searchByName(String name, int page, int size) {
        log.info("CACHE MISS: searching '{}' in MySQL", name);
        return ProductPage.of(products.findByNameContainingIgnoreCaseAndActiveTrue(name.trim(), pageable(page, size)));
    }

    @Cacheable(cacheNames = "product", key = "#id")
    public ProductResponse getProduct(Long id) {
        log.info("CACHE MISS: reading product {} from MySQL", id);
        return products.findByIdAndActiveTrue(id)
                .map(ProductResponse::from)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Caching(evict = {
            @CacheEvict(cacheNames = "product", key = "#id"),
            @CacheEvict(cacheNames = "productPage", allEntries = true)
    })
    @Transactional
    public ProductResponse updateProduct(Long id, UpdateProductRequest request) {
        Product product = products.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
        product.setName(request.name());
        product.setDescription(request.description());
        product.setUnitPrice(request.unitPrice());
        product.setImageUrl(request.imageUrl());
        product.setActive(request.active());
        return ProductResponse.from(products.saveAndFlush(product));
    }

    private Pageable pageable(int page, int size) {
        return PageRequest.of(page, size, Sort.by("id"));
    }
}