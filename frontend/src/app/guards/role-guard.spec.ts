import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { RoleGuard } from './role-guard';
import {
  ROLE_ACCESS_STRATEGIES, ClienteAccessStrategy, AdministradorAccessStrategy,
  VentasAccessStrategy, CatalogadorAccessStrategy
} from '../security/role-access.strategy';

describe('RoleGuard', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        RoleGuard,
        { provide: ROLE_ACCESS_STRATEGIES, useClass: ClienteAccessStrategy, multi: true },
        { provide: ROLE_ACCESS_STRATEGIES, useClass: AdministradorAccessStrategy, multi: true },
        { provide: ROLE_ACCESS_STRATEGIES, useClass: VentasAccessStrategy, multi: true },
        { provide: ROLE_ACCESS_STRATEGIES, useClass: CatalogadorAccessStrategy, multi: true },
      ]
    });
  });

  it('se crea con las estrategias de roles configuradas', () => {
    expect(TestBed.inject(RoleGuard)).toBeTruthy();
  });
});
