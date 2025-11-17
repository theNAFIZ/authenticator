import {Injectable, signal} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable, tap} from 'rxjs';
import {ApiResponse, User} from '../models/types';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = '/api';

  user = signal<User | null>(null);
  isAuthenticated = signal<boolean>(false);

  constructor(private http: HttpClient) {
    this.loadUser();
  }

  private loadUser() {
    const token = localStorage.getItem('token');
    const email = localStorage.getItem('email');
    const userId = localStorage.getItem('userId');

    if (token && email && userId) {
      this.user.set({ token, email, userId: +userId });
      this.isAuthenticated.set(true);
    }
  }

  register(email: string, password: string): Observable<ApiResponse<User>> {
    return this.http.post<ApiResponse<User>>(`${this.apiUrl}/auth/register`, { email, password })
      .pipe(tap(response => {
        if (response.success) {
          this.setUser(response.data);
        }
      }));
  }

  login(email: string, password: string): Observable<ApiResponse<User>> {
    return this.http.post<ApiResponse<User>>(`${this.apiUrl}/auth/login`, { email, password })
      .pipe(tap(response => {
        if (response.success) {
          this.setUser(response.data);
        }
      }));
  }

  private setUser(user: User) {
    localStorage.setItem('token', user.token);
    localStorage.setItem('email', user.email);
    localStorage.setItem('userId', user.userId.toString());
    this.user.set(user);
    this.isAuthenticated.set(true);
  }

  logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('email');
    localStorage.removeItem('userId');
    this.user.set(null);
    this.isAuthenticated.set(false);
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }
}
