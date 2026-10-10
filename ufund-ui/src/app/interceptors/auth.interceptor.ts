import { environment } from '../../environments/environment';
import { HttpInterceptorFn } from '@angular/common/http';
import { AuthService } from '../services/auth.service';
import { inject } from '@angular/core';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  if (!environment.authEnabled) {
    return next(req);
  }

  const authService = inject(AuthService);
  const token = authService.getToken();

  if (token && token !== 'dev-token') {
    const cloned = req.clone({
      setHeaders: { Authorization: `Bearer ${token}` },
    });
    return next(cloned);
  }

  return next(req);
};
