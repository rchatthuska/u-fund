import { environment } from '../../environments/environment';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { inject } from '@angular/core';

export const authGuard: CanActivateFn = () => {
  if (!environment.authEnabled) {
    return true;
  }

  const authService = inject(AuthService);
  const router = inject(Router);

  if (authService.isLoggedIn() && !authService.isManager()) {
    return true;
  }

  return router.createUrlTree(['/']);
};
