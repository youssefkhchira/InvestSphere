import { Routes } from '@angular/router';
import { LoginComponent } from './features/auth/login.component';
import { RegisterComponent } from './features/auth/register.component';
import { ProjectsComponent } from './features/projects/projects.component';
import { authGuard } from './core/auth/auth.guard';
import { guestGuard } from './core/auth/guest.guard';
import { projectOwnerGuard } from './core/auth/project-owner.guard';

export const routes: Routes = [
  { path: 'login', component: LoginComponent, canActivate: [guestGuard] },
  { path: 'register', component: RegisterComponent, canActivate: [guestGuard] },
  { path: 'projects', component: ProjectsComponent, canActivate: [authGuard] },
  { path: 'my-projects', canActivate: [authGuard, projectOwnerGuard], loadComponent: () => import('./features/projects/my-projects.component').then(module => module.MyProjectsComponent) },
  { path: '', canActivate: [authGuard], loadComponent: () => import('./features/dashboard/dashboard.component').then(module => module.DashboardComponent) },
  { path: '**', redirectTo: '' }
];
