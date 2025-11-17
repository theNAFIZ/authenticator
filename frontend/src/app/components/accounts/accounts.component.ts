import {Component, OnInit, signal} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {TotpService} from '../../services/totp.service';

@Component({
  selector: 'app-accounts',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="card">
      <h3 style="margin-bottom: 16px;">Add Account</h3>

      <form (ngSubmit)="addAccount()">
        <input
          type="text"
          class="input"
          [(ngModel)]="accountName"
          name="accountName"
          placeholder="Account name (e.g., Microsoft)"
        />
        <input
          type="text"
          class="input"
          [(ngModel)]="totpSecret"
          name="totpSecret"
          placeholder="TOTP Secret (Base32)"
        />

        @if (addError()) {
          <div class="error-message">{{ addError() }}</div>
        }

        <button type="submit" class="btn" [disabled]="addLoading()">
          {{ addLoading() ? 'Adding...' : 'Add Account' }}
        </button>
      </form>
    </div>

    <div class="card">
      <h3 style="margin-bottom: 16px;">Your Accounts</h3>

      @if (totpService.loading()) {
        <div class="loading">
          <div class="spinner"></div>
        </div>
      } @else if (totpService.accounts().length === 0) {
        <div class="empty-state">
          <p>No accounts yet. Add your first one above! 🔐</p>
        </div>
      } @else {
        @for (account of totpService.accounts(); track account.id) {
          <div class="account-item" (click)="selectAccount(account.accountName)">
            <div>
              <strong>{{ account.accountName }}</strong>
            </div>
            <button
              class="icon-btn"
              (click)="deleteAccount($event, account.accountName)"
              title="Delete"
            >
              🗑️
            </button>
          </div>
        }
      }
    </div>
  `
})
export class AccountsComponent implements OnInit {
  accountName = '';
  totpSecret = '';
  addLoading = signal(false);
  addError = signal('');

  constructor(public totpService: TotpService) {}

  ngOnInit() {
    this.totpService.loadAccounts().subscribe();
  }

  addAccount() {
    if (!this.accountName || !this.totpSecret) {
      this.addError.set('Please fill all fields');
      return;
    }

    this.addLoading.set(true);
    this.addError.set('');

    this.totpService.addAccount(this.accountName, this.totpSecret).subscribe({
      next: (response) => {
        this.addLoading.set(false);
        if (response.success) {
          this.accountName = '';
          this.totpSecret = '';
        } else {
          this.addError.set(response.message);
        }
      },
      error: (err) => {
        this.addLoading.set(false);
        this.addError.set(err.error?.message || 'Failed to add account');
      }
    });
  }

  selectAccount(accountName: string) {
    this.totpService.getCode(accountName).subscribe();
  }

  deleteAccount(event: Event, accountName: string) {
    event.stopPropagation();
    if (confirm(`Delete ${accountName}?`)) {
      this.totpService.deleteAccount(accountName).subscribe();
    }
  }
}
