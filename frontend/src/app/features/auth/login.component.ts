import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
@Component({ selector: 'is-login', standalone: true, imports: [ReactiveFormsModule, RouterLink], template: `
<section class="auth-layout"><div class="auth-copy"><div class="eyebrow">INVEST WITH PURPOSE</div><h1>Capital for ideas that <span>move the world.</span></h1><p>Explore a more transparent approach to participating in real-economy projects.</p><div class="trust-line">Sharia governance · Clear risk disclosure · Accountable operations</div></div>
<div class="panel auth-panel"><div class="eyebrow">WELCOME BACK</div><h2>Sign in</h2><p class="muted">Access your InvestSphere workspace.</p>@if (registered) { <p class="muted" role="status">Account created. Sign in to continue.</p> }<form [formGroup]="form" (ngSubmit)="submit()"><label>Email address<input type="email" formControlName="email" placeholder="you@example.com" autocomplete="email"></label><label>Password<input type="password" formControlName="password" placeholder="Your password" autocomplete="current-password"></label>@if (error()) { <p class="error">{{ error() }}</p> }<button class="button button-primary full" [disabled]="form.invalid || loading()">{{ loading() ? 'Signing in…' : 'Sign in' }}</button></form><p class="fine-print">New to the platform? <a routerLink="/register" class="text-link">Create an account</a>.</p></div></section>` })
export class LoginComponent {
  private readonly fb=inject(FormBuilder); private readonly auth=inject(AuthService); private readonly router=inject(Router); private readonly route=inject(ActivatedRoute);
  readonly loading=signal(false); readonly error=signal('');
  readonly registered=this.route.snapshot.queryParamMap.get('registered') === 'true';
  readonly form=this.fb.nonNullable.group({email:['',[Validators.required,Validators.email]],password:['',[Validators.required]]});
  submit(): void { if(this.form.invalid)return; this.loading.set(true);this.error.set('');this.auth.login(this.form.getRawValue()).subscribe({next:()=>{this.loading.set(false);void this.router.navigateByUrl('/');},error:()=>{this.loading.set(false);this.error.set('Unable to sign in. Check your credentials and backend connection.');}}); }
}
