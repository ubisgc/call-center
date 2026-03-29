import { Injectable } from '@angular/core';

const KEY = 'cc_api_token';

@Injectable({ providedIn: 'root' })
export class AuthService {
  getToken(): string | null { return sessionStorage.getItem(KEY); }
  setToken(token: string): void { sessionStorage.setItem(KEY, token); }
  hasToken(): boolean { return !!this.getToken(); }
}
