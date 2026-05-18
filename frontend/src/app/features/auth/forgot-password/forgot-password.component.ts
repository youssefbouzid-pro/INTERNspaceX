import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';

@Component({
  selector: 'app-forgot-password',
  standalone: true,
  imports: [RouterLink, MatIconModule, MatButtonModule],
  template: `
    <div class="form-page form-page--auth">
      <div class="form-page__overlay" aria-hidden="true"></div>
      <div class="form-container form-container--auth">
        <div class="form-card form-card--auth" style="text-align: center;">
          <div class="form-brand-icon" aria-hidden="true">
            <mat-icon>lock_reset</mat-icon>
          </div>
          <h1 class="form-card__title">Reset password</h1>
          <p class="form-card__subtitle" style="margin-bottom: 24px;">
            Contact your administrator to reset your INTERNspaceX account password.
          </p>
          <div class="form-actions">
            <a mat-flat-button color="primary" routerLink="/login" class="btn-primary">Back to login</a>
          </div>
        </div>
      </div>
    </div>
  `,
})
export class ForgotPasswordComponent {}
