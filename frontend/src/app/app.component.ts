import {Component} from '@angular/core';
import {CommonModule} from '@angular/common';
import {AuthService} from './services/auth.service';
import {ThemeService} from './services/theme.service';
import {AuthComponent} from './components/auth/auth.component';
import {AccountsComponent} from './components/accounts/accounts.component';
import {CodeDisplayComponent} from './components/code-display/code-display.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    CommonModule,
    AuthComponent,
    AccountsComponent,
    CodeDisplayComponent
  ],
  template: `
    <div class="container">
      <div class="header">
        <div class="logo">🔐 TOTP Auth</div>
        <div style="display: flex; gap: 12px; align-items: center;">
          <button class="icon-btn" (click)="themeService.toggle()" title="Toggle theme">
            {{ themeService.isDark() ? '☀️' : '🌙' }}
          </button>
          @if (authService.isAuthenticated()) {
            <button class="icon-btn" (click)="logout()" title="Logout">
              🚪
            </button>
          }
        </div>
      </div>

      @if (!authService.isAuthenticated()) {
        <app-auth />
      } @else {
        <app-code-display />
        <app-accounts />
      }
    </div>
  `
})
export class AppComponent {
  constructor(
    public authService: AuthService,
    public themeService: ThemeService
  ) {}

  logout() {
    if (confirm('Are you sure you want to logout?')) {
      this.authService.logout();
    }
  }
}
