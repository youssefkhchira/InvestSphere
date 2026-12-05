import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth/auth.service';
@Component({ selector: 'is-root', standalone: true, imports: [RouterOutlet, RouterLink], template: `
<header class="topbar"><a class="brand" routerLink="/">Invest<span>Sphere</span></a>@if (auth.isAuthenticated()) { <nav><a routerLink="/projects">Projects</a><a routerLink="/">Dashboard</a>@if (canManageProjects()) { <a routerLink="/my-projects">My projects</a> }</nav> }<div class="actions">@if (auth.isAuthenticated()) { <button class="button button-ghost" (click)="logout()">Sign out</button> } @else { <a class="button button-primary" routerLink="/login">Sign in</a> }</div></header>
<main class="page"><router-outlet /></main><footer>InvestSphere · Ethical investment infrastructure · Demo environment</footer>` })
export class AppComponent {
  readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  canManageProjects(): boolean {
    const role = this.auth.currentUser()?.role;
    return role === 'PROJECT_OWNER' || role === 'ADMIN' || role === 'SUPER_ADMIN';
  }
  logout(): void { this.auth.logout(); void this.router.navigateByUrl('/login'); }
}
  
