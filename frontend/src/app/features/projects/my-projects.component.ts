import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ProjectsService } from './projects.service';
import { Project } from './project.models';

@Component({
  selector: 'is-my-projects',
  standalone: true,
  imports: [ReactiveFormsModule],
  template: `
    <section class="section-heading">
      <div>
        <div class="eyebrow">PROJECT OWNER WORKSPACE</div>
        <h1>My projects</h1>
        <p class="muted">Create a draft and submit it for review. Publication requires Sharia approval.</p>
      </div>
    </section>

    <section class="panel">
      <h2>Create a project draft</h2>
      <form [formGroup]="form" (ngSubmit)="create()">
        <label>Project title<input formControlName="title" maxlength="180"></label>
        <label>Summary<input formControlName="summary" maxlength="600"></label>
        <label>Description<textarea formControlName="description" rows="5"></textarea></label>
        <label>Category<input formControlName="category" maxlength="60" placeholder="Renewable energy"></label>
        <label>Funding target<input type="number" formControlName="targetAmount" min="0.0001" step="0.0001"></label>
        <label>Currency<select formControlName="currency"><option value="TND">TND</option><option value="EUR">EUR</option><option value="USD">USD</option></select></label>
        @if (createError()) { <p class="error">{{ createError() }}</p> }
        <button class="button button-primary" [disabled]="form.invalid || creating()">
          {{ creating() ? 'Creating…' : 'Create draft' }}
        </button>
      </form>
    </section>

    <section class="section-heading">
      <div><h2>Submitted and draft projects</h2></div>
    </section>
    @if (loading()) {
      <div class="panel">Loading your projects…</div>
    } @else if (loadError()) {
      <div class="panel error">{{ loadError() }}</div>
    } @else if (projects().length === 0) {
      <div class="panel empty"><p class="muted">You have not created any projects yet.</p></div>
    } @else {
      <div class="project-grid">
        @for (project of projects(); track project.id) {
          <article class="panel project-card">
            <div class="project-meta"><span class="tag">{{ project.category }}</span><span class="tag muted-tag">{{ project.status }}</span></div>
            <h3>{{ project.title }}</h3>
            <p>{{ project.summary }}</p>
            <div class="project-footer"><span class="muted">Funding target</span><strong>{{ project.targetAmount }} {{ project.currency }}</strong></div>
            @if (project.status === 'DRAFT' || project.status === 'REJECTED') {
              <button class="button button-primary" [disabled]="submittingId() === project.id" (click)="submit(project)">
                {{ submittingId() === project.id ? 'Submitting…' : 'Submit for review' }}
              </button>
            }
          </article>
        }
      </div>
    }
    @if (actionError()) { <p class="error">{{ actionError() }}</p> }
  `
})
export class MyProjectsComponent {
  private readonly fb = inject(FormBuilder);
  private readonly service = inject(ProjectsService);
  readonly projects = signal<Project[]>([]);
  readonly loading = signal(true);
  readonly loadError = signal('');
  readonly createError = signal('');
  readonly actionError = signal('');
  readonly creating = signal(false);
  readonly submittingId = signal<string | null>(null);
  readonly form = this.fb.nonNullable.group({
    title: ['', [Validators.required, Validators.maxLength(180)]],
    summary: ['', [Validators.required, Validators.maxLength(600)]],
    description: ['', Validators.required],
    category: ['', [Validators.required, Validators.maxLength(60)]],
    targetAmount: [0.0001, [Validators.required, Validators.min(0.0001)]],
    currency: ['TND', [Validators.required, Validators.pattern(/^[A-Za-z]{3}$/)]]
  });

  constructor() {
    this.loadProjects();
  }

  create(): void {
    if (this.form.invalid || this.creating()) return;
    this.creating.set(true);
    this.createError.set('');
    this.service.create(this.form.getRawValue()).subscribe({
      next: project => {
        this.projects.update(projects => [project, ...projects]);
        this.form.reset({ title: '', summary: '', description: '', category: '', targetAmount: 0.0001, currency: 'TND' });
        this.creating.set(false);
      },
      error: () => {
        this.createError.set('Could not create the draft. Check the project details and backend connection.');
        this.creating.set(false);
      }
    });
  }

  submit(project: Project): void {
    if (this.submittingId()) return;
    this.submittingId.set(project.id);
    this.actionError.set('');
    this.service.submit(project.id).subscribe({
      next: updated => {
        this.projects.update(projects => projects.map(item => item.id === updated.id ? updated : item));
        this.submittingId.set(null);
      },
      error: () => {
        this.actionError.set(`Could not submit "${project.title}" for review.`);
        this.submittingId.set(null);
      }
    });
  }

  private loadProjects(): void {
    this.service.mine().subscribe({
      next: projects => {
        this.projects.set(projects);
        this.loading.set(false);
      },
      error: () => {
        this.loadError.set('Could not load your projects. Is the backend running?');
        this.loading.set(false);
      }
    });
  }
}
