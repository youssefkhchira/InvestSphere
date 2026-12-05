import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
@Component({
  selector: 'is-dashboard',
  standalone: true,
  imports: [RouterLink],
  template: `
    <section class="section-heading">
      <div>
        <div class="eyebrow">ACCOUNT WORKSPACE</div>
        <h1>Welcome, {{ auth.currentUser()?.fullName || 'Investor' }}</h1>
        @if (canManageProjects()) {
          <p class="muted">Manage project drafts and follow their review status.</p>
        } @else {
          <p class="muted">Your investment workspace is ready for the next development phase.</p>
        }
      </div>
    </section>
    @if (canManageProjects()) {
      <article class="panel callout">
        <div>
          <div class="eyebrow">PROJECT OWNER TOOLS</div>
          <h2>Prepare a project for review.</h2>
          <p class="muted">Create a draft, submit it to the review workflow, and track its status.</p>
          <a class="button button-primary" routerLink="/my-projects">Manage my projects</a>
        </div>
        <div class="callout-mark">IS</div>
      </article>
    } @else {
      <div class="metric-grid">
        <article class="panel metric"><span class="muted">Portfolio value</span><strong>—</strong><small>Available after ledger integration</small></article>
        <article class="panel metric"><span class="muted">Active investments</span><strong>0</strong><small>No investments recorded</small></article>
        <article class="panel metric"><span class="muted">Distributions</span><strong>—</strong><small>Not enabled in this build</small></article>
      </div>
      <article class="panel callout">
        <div>
          <div class="eyebrow">DISCOVER</div>
          <h2>Find projects aligned with your values.</h2>
          <p class="muted">Browse public project information and learn about the platform's review process.</p>
          <a class="button button-primary" routerLink="/projects">Explore projects</a>
        </div>
        <div class="callout-mark">IS</div>
      </article>
    }
    <p class="fine-print">This is a development environment. No real-money investment, payment, custody or profit distribution is available.</p>
  `
})
export class DashboardComponent {
  readonly auth = inject(AuthService);

  canManageProjects(): boolean {
    const role = this.auth.currentUser()?.role;
    return role === 'PROJECT_OWNER' || role === 'ADMIN' || role === 'SUPER_ADMIN';
  }
}
