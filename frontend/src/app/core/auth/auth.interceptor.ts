import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, switchMap, throwError } from 'rxjs';
import { AuthService } from './auth.service';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const isAuthEndpoint = request.url.includes('/api/v1/auth/');
  const withAccessToken = () => {
    const token = auth.accessToken;
    return token ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : request;
  };
  return next(withAccessToken()).pipe(catchError((error: unknown) => {
    if (!(error instanceof HttpErrorResponse) || error.status !== 401 || isAuthEndpoint || !auth.isAuthenticated()) {
      return throwError(() => error);
    }
    return auth.refresh().pipe(
      switchMap(() => next(withAccessToken())),
      catchError(refreshError => {
        auth.logout();
        void router.navigateByUrl('/login');
        return throwError(() => refreshError);
      })
    );
  }));
};
