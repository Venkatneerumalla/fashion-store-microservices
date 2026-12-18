import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { BehaviorSubject, tap } from 'rxjs';

interface TokenResponse {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
}

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private readonly key = 'access_token';
  loggedIn = new BehaviorSubject<boolean>(false);

  constructor(private http: HttpClient) {
    this.loggedIn.next(this.token !== null && !this.isExpired());
  }

  get token(): string | null {
    return sessionStorage.getItem(this.key);
  }

  login(email: string, password: string) {
    return this.http
      .post<TokenResponse>('/auth/login', { email, password })
      .pipe(
        tap((response) => {
          sessionStorage.setItem(this.key, response.accessToken);
          this.loggedIn.next(true);
        })
      );
  }

  register(email: string, password: string) {
    return this.http.post('/auth/register', { email, password });
  }

  logout() {
    sessionStorage.removeItem(this.key);
    this.loggedIn.next(false);
  }

  isExpired(): boolean {
    const token = this.token;
    if (!token) {
      return true;
    }
    try {
      const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
      const exp = JSON.parse(atob(payload)).exp;
      return exp * 1000 < Date.now();
    } catch {
      return true;
    }
  }
}