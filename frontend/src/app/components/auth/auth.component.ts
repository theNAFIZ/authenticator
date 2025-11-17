import {Component, signal} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {AuthService} from '../../services/auth.service';

@Component({
  selector: 'app-auth',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="card">
      <h2 style="margin-bottom: 24px; text-align: center;">
        {{ isLogin() ? 'Sign In' : 'Create Account' }}
      </h2>

      <form (ngSubmit)="submit()">
        <div class="form-group">
          <label class="label">Email</label>
          <input
            type="email"
            class="input"
            [(ngModel)]="email"
            name="email"
            placeholder="you@example.com"
            required
          />
        </div>

        <div class="form-group">
          <label class="label">Password</label>
          <input
            type="password"
            class="input"
            [(ngModel)]="password"
            name="password"
            placeholder="••••••••"
            required
          />
        </div>

        @if (error()) {
          <div class="error-message">{{ error() }}</div>
        }

        <button type="submit" class="btn" [disabled]="loading()">
          {{ loading() ? 'Please wait...' : (isLogin() ? 'Sign In' : 'Sign Up') }}
        </button>
      </form>

      <div style="text-align: center; margin-top: 16px; color: var(--text-secondary); font-size: 14px;">
        {{ isLogin() ? "Don't have an account?" : "Already have an account?" }}
        <a
          href="#"
          (click)="toggleMode($event)"
          style="color: var(--accent); margin-left: 4px; text-decoration: none;"
        >
          {{ isLogin() ? 'Sign Up' : 'Sign In' }}
        </a>
      </div>
    </div>
  `
})
export class AuthComponent {
  isLogin = signal(true);
  email = '';
  password = '';
  loading = signal(false);
  error = signal('');

  constructor(private authService: AuthService) {}

  toggleMode(event: Event) {
    event.preventDefault();
    this.isLogin.update(value => !value);
    this.error.set('');
  }

  submit() {
    this.error.set('');
    this.loading.set(true);

    const action = this.isLogin()
      ? this.authService.login(this.email, this.password)
      : this.authService.register(this.email, this.password);

    action.subscribe({
      next: (response) => {
        this.loading.set(false);
        if (!response.success) {
          this.error.set(response.message);
        }
      },
      error: (err) => {
        this.loading.set(false);
        this.error.set(err.error?.message || 'An error occurred');
      }
    });
  }
}
