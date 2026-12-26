import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import {
  Subscription,
  catchError,
  of,
  switchMap,
  takeWhile,
  timer,
} from 'rxjs';
import { CheckoutService, OrderStatus } from '../../services/checkout.service';

@Component({
  selector: 'app-order-status',
  templateUrl: './order-status.component.html',
})
export class OrderStatusComponent implements OnInit, OnDestroy {
  trackingNumber = '';
  status: OrderStatus | null = null;
  error = '';
  gaveUp = false;
  private subscription?: Subscription;

  constructor(
    private route: ActivatedRoute,
    private checkout: CheckoutService
  ) {}

  ngOnInit() {
    this.trackingNumber =
      this.route.snapshot.paramMap.get('trackingNumber') ?? '';

    // Ask every 2 seconds until the order is decided, for at most about a minute.
    this.subscription = timer(0, 2000)
      .pipe(
        switchMap(() =>
          this.checkout
            .getOrderStatus(this.trackingNumber)
            .pipe(catchError(() => of(null)))
        ),
        takeWhile(
          (s, index) => (s === null || s.status === 'PENDING') && index < 30,
          true
        )
      )
      .subscribe({
        next: (s) => {
          if (s) {
            this.status = s;
            this.error = '';
          } else {
            this.error = 'Could not load the order status, trying again...';
          }
        },
        complete: () => {
          this.gaveUp = this.status === null || this.status.status === 'PENDING';
        },
      });
  }

  ngOnDestroy() {
    this.subscription?.unsubscribe();
  }

  get pending(): boolean {
    return (
      !this.gaveUp &&
      (this.status === null || this.status.status === 'PENDING')
    );
  }

  get reason(): string {
    const r = this.status?.cancellationReason ?? '';
    if (r.startsWith('INSUFFICIENT_STOCK')) {
      return 'An item in your order is out of stock.';
    }
    if (r.startsWith('PAYMENT_FAILED')) {
      return 'Your payment was declined.';
    }
    if (r.startsWith('UNKNOWN_PRODUCT')) {
      return 'An item in your order is no longer available.';
    }
    return r;
  }
}