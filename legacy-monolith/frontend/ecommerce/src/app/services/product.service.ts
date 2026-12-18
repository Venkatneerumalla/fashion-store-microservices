import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Product } from '../common/product';
import { map } from 'rxjs/operators';
import { ProductCategory } from '../common/product-category';

@Injectable({
  providedIn: 'root',
})
export class ProductService {
  baseUrl = '/api/products';
  categoryUrl = '/api/product-category';

  constructor(private http: HttpClient) {}

  getProductList(theCategoryId: number) {
    let searchUrl =
      '/api/products/search/findByCategoryId?id=' +
      theCategoryId;
    return this.http
      .get<GetResponseProducts>(searchUrl)
      .pipe(map((response) => response._embedded.products));
  }

  getProductCategories() {
    return this.http
      .get<GetResponseProductCategory>(this.categoryUrl)
      .pipe(map((response) => response._embedded.productCategory));
  }
  searchProducts(theKeyword: string) {
    let searchProductsUrl =
      '/api/products/search/findByNameContaining?name=' +
      theKeyword;
    return this.http
      .get<GetResponseProducts>(searchProductsUrl)
      .pipe(map((response) => response._embedded.products));
  }

  getProduct(theProductId: number) {
    let productDetailsUrl =
      '/api/products/' + theProductId;
    return this.http.get<Product>(productDetailsUrl);
  }
}

interface GetResponseProducts {
  _embedded: {
    products: Product[];
  };
}

interface GetResponseProductCategory {
  _embedded: {
    productCategory: ProductCategory[];
  };
}
