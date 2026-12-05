import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  selector: 'is-register', standalone: true, imports: [ReactiveFormsModule, RouterLink],
  template: `
  <section class="auth-layout">
    <div class="auth-copy"><div class="eyebrow">BUILD WITH PURPOSE</div><h1>Join a more <span>transparent economy.</span></h1><p>Create an account to explore eligible real-economy opportunities or submit a project for review.</p><div class="trust-line">No guaranteed returns · Risk disclosures · Sharia review workflow</div></div>
    <div class="panel auth-panel"><div class="eyebrow">GET STARTED</div><h2>Create account</h2><p class="muted">Choose the account type that matches your role.</p>
      <form [formGroup]="form" (ngSubmit)="submit()">
        <label>Full name<input type="text" formControlName="fullName" autocomplete="name"></label>
        <label>Email address<input type="email" formControlName="email" autocomplete="email"></label>
        <label>Password<input type="password" formControlName="password" autocomplete="new-password"><small>At least 12 characters.</small></label>
        <label>Account type<select formControlName="accountType"><option value="INVESTOR">Investor</option><option value="PROJECT_OWNER">Project owner</option></select></label>
        @if (error()) { <p class="error">{{ error() }}</p> }
        <button class="button button-primary full" [disabled]="form.invalid || loading()">{{ loading() ? 'Creating account…' : 'Create account' }}</button>
      </form>
      <p class="fine-print">Creating an account does not authorize you to invest or raise funds. Eligibility and project approvals apply.</p>
      <a routerLink="/login" class="text-link">Already registered? Sign in →</a>
    </div>
  </section>`
})
export class RegisterComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  readonly loading = signal(false);
  readonly error = signal('');
  readonly form = this.fb.nonNullable.group({
    fullName: ['', [Validators.required, Validators.maxLength(160)]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(12), Validators.maxLength(72)]],
    accountType: ['INVESTOR' as 'INVESTOR' | 'PROJECT_OWNER', Validators.required]
  });
  submit(): void {
    if (this.form.invalid) return;
    this.loading.set(true); this.error.set('');
    this.auth.register(this.form.getRawValue()).subscribe({
      next: () => { this.loading.set(false); void this.router.navigate(['/login'], { queryParams: { registered: true } }); },
      error: () => { this.loading.set(false); this.error.set('Registration failed. Check your details or try another email address.'); }
    });
  }
}
