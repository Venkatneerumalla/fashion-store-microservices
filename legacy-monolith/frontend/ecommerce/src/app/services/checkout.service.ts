import { HttpClient, HttpClientModule } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Country } from '../common/country';
import { map } from 'rxjs';
import { response } from 'express';
import { State } from '../common/state';
import { Purchase } from '../common/purchase';

@Injectable({
  providedIn: 'root',
})
export class CheckoutService {
  countriesUrl = '/api/countries';
  statesUrl = '/api/states';
  purchasseUrl = '/api/checkout/purchase';
  statusUrl = '/api/checkout/status/';

  constructor(private httpClient: HttpClient) {}

  placeOrder(purchase: Purchase) {
    return this.httpClient.post<Purchase>(this.purchasseUrl, purchase);
  }

  getOrderStatus(trackingNumber: string) {
    return this.httpClient.get<OrderStatus>(this.statusUrl + trackingNumber);
  }

  getCountries() {
    return this.httpClient
      .get<GetResponseCountries>(this.countriesUrl)
      .pipe(map((response) => response._embedded.countries));
  }

  getStates(theCountryCode: string) {
    return this.httpClient
      .get<GetResponseStates>(
        this.statesUrl + '/search/findByCountryCode?code=' + theCountryCode
      )
      .pipe(map((response) => response._embedded.states));
  }
}

interface GetResponseCountries {
  _embedded: {
    countries: Country[];
  };
}
interface GetResponseStates {
  _embedded: {
    states: State[];
  };
}

export interface OrderStatus {
  orderTrackingNumber: string;
  status: string;
  cancellationReason: string | null;
  totalPrice: number;
}
