import { inject } from '@angular/core';
import { CanActivateFn, Router, ActivatedRouteSnapshot, RouterStateSnapshot } from '@angular/router';
import { AuthService } from '../services/auth.service';

export function authGuard(allowedRoles?: string[]): CanActivateFn {
  return (route: ActivatedRouteSnapshot, state: RouterStateSnapshot) => {
    const auth = inject(AuthService);
    const router = inject(Router);

    if (auth.loading()) {
      return true;
    }

    if (!auth.isAuthenticated()) {
      router.navigate(['/login']);
      return false;
    }

    const user = auth.user();
    if (user?.mustChangePassword && !state.url.startsWith('/change-password')) {
      router.navigate(['/change-password']);
      return false;
    }

    if (allowedRoles?.length && user && !allowedRoles.includes(user.role)) {
      alert(
        "Vous n'avez pas le droit d'accéder à cette fonctionnalité. Veuillez contacter votre administrateur."
      );
      router.navigate(['/login']);
      return false;
    }

    return true;
  };
}
