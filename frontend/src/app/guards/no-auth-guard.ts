import { Injectable } from '@angular/core';
import { CanActivate, Router } from '@angular/router';
import { AuthService } from '../services/auth';
import { RoleAccessRegistry } from '../security/role-access.strategy';

@Injectable({ providedIn: 'root' })
export class NoAuthGuard implements CanActivate {
  constructor(
    private authService: AuthService,
    private router: Router,
    private roles: RoleAccessRegistry
  ) {}

  canActivate(): boolean {
    if (!this.authService.isLoggedIn()) return true;
    let rol: unknown;
    try {
      rol = JSON.parse(localStorage.getItem('usuario') || '{}')?.rol;
    } catch {
      rol = undefined;
    }
    const estrategia = this.roles.forRole(rol);
    if (!estrategia) {
      localStorage.removeItem('usuario');
      return true;
    }
    this.router.navigate([estrategia.homeRoute]);
    return false;
  }
}
