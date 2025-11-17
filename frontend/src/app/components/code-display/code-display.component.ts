import {Component, effect, OnDestroy} from '@angular/core';
import {CommonModule} from '@angular/common';
import {TotpService} from '../../services/totp.service';
import {interval, Subscription} from 'rxjs';

@Component({
  selector: 'app-code-display',
  standalone: true,
  imports: [CommonModule],
  template: `
    @if (totpService.currentCode()) {
      <div class="card">
        <h3 style="margin-bottom: 8px; text-align: center;">
          {{ totpService.currentCode()!.accountName }}
        </h3>

        <div class="code-display">
          {{ totpService.currentCode()!.code }}
        </div>

        <div class="timer">
          <div
            class="timer-bar"
            [style.width.%]="(timerProgress() / 30) * 100"
          ></div>
        </div>

        <p style="text-align: center; margin-top: 8px; color: var(--text-secondary); font-size: 14px;">
          Valid for {{ timerProgress() }}s
        </p>

        <button
          class="btn btn-secondary"
          style="margin-top: 16px;"
          (click)="copyCode()"
        >
          {{ copied ? '✓ Copied!' : 'Copy Code' }}
        </button>
      </div>
    }
  `
})
export class CodeDisplayComponent implements OnDestroy {
  timerProgress = () => this.totpService.currentCode()?.validFor || 0;
  copied = false;
  private timerSubscription?: Subscription;

  constructor(public totpService: TotpService) {
    effect(() => {
      const code = this.totpService.currentCode();
      if (code) {
        this.startTimer();
      }
    });
  }

  startTimer() {
    this.timerSubscription?.unsubscribe();

    this.timerSubscription = interval(1000).subscribe(() => {
      const code = this.totpService.currentCode();
      if (code && code.validFor > 0) {
        code.validFor--;
        if (code.validFor === 0) {
          // Refresh code
          this.totpService.getCode(code.accountName).subscribe();
        }
      }
    });
  }

  copyCode() {
    const code = this.totpService.currentCode()?.code;
    if (code) {
      navigator.clipboard.writeText(code);
      this.copied = true;
      setTimeout(() => this.copied = false, 2000);
    }
  }

  ngOnDestroy() {
    this.timerSubscription?.unsubscribe();
  }
}
