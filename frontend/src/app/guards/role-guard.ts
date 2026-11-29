import { Injectable } from '@angular/core';
import { CanActivate, ActivatedRouteSnapshot, RouterStateSnapshot, Router } from '@angular/router';
import { RoleAccessRegistry } from '../security/role-access.strategy';

@Injectable({ providedIn: 'root' })
export class RoleGuard implements CanActivate {
  constructor(private readonly roleAccess: RoleAccessRegistry, private readonly router: Router) {}

  canActivate(_next: ActivatedRouteSnapshot, state: RouterStateSnapshot): boolean {
    let role: unknown;
    try {
      role = JSON.parse(localStorage.getItem('usuario') || '{}')?.rol;
    } catch {
      role = undefined;
    }

    const strategy = this.roleAccess.forRole(role);
    if (!strategy) {
      this.router.navigate(['/login'], { queryParams: { error: 'no-auth' } });
      return false;
    }

    if (strategy.canAccess(state.url)) {
      return true;
    }
    this.router.navigate([strategy.homeRoute]);
    return false;
  }
}
