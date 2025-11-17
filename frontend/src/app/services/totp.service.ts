import {Injectable, signal} from '@angular/core';
import {HttpClient, HttpHeaders} from '@angular/common/http';
import {Observable, tap} from 'rxjs';
import {Account, ApiResponse, TOTPCode} from '../models/types';
import {AuthService} from './auth.service';

@Injectable({
  providedIn: 'root'
})
export class TotpService {
  private apiUrl = '/api/totp';

  accounts = signal<Account[]>([]);
  currentCode = signal<TOTPCode | null>(null);
  loading = signal<boolean>(false);

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) {}

  private getHeaders(): HttpHeaders {
    const token = this.authService.getToken();
    return new HttpHeaders({
      'Authorization': `Bearer ${token}`
    });
  }

  loadAccounts(): Observable<ApiResponse<Account[]>> {
    this.loading.set(true);
    return this.http.get<ApiResponse<Account[]>>(`${this.apiUrl}/accounts`, {
      headers: this.getHeaders()
    }).pipe(
      tap(response => {
        this.loading.set(false);
        if (response.success) {
          this.accounts.set(response.data);
        }
      })
    );
  }

  addAccount(accountName: string, totpSecret: string): Observable<ApiResponse<Account>> {
    return this.http.post<ApiResponse<Account>>(`${this.apiUrl}/accounts`,
      { accountName, totpSecret },
      { headers: this.getHeaders() }
    ).pipe(
      tap(() => this.loadAccounts().subscribe())
    );
  }

  getCode(accountName: string): Observable<ApiResponse<TOTPCode>> {
    return this.http.get<ApiResponse<TOTPCode>>(`${this.apiUrl}/accounts/${accountName}/code`, {
      headers: this.getHeaders()
    }).pipe(
      tap(response => {
        if (response.success) {
          this.currentCode.set(response.data);
        }
      })
    );
  }

  deleteAccount(accountName: string): Observable<ApiResponse<void>> {
    return this.http.delete<ApiResponse<void>>(`${this.apiUrl}/accounts/${accountName}`, {
      headers: this.getHeaders()
    }).pipe(
      tap(() => this.loadAccounts().subscribe())
    );
  }
}
