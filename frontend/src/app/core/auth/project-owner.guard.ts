import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

export const projectOwnerGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const role = auth.currentUser()?.role;
  return role === 'PROJECT_OWNER' || role === 'ADMIN' || role === 'SUPER_ADMIN'
    ? true
    : router.createUrlTree(['/']);
};
