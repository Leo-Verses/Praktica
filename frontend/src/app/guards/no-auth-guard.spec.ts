import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { AuthService } from '../services/auth';
import { NoAuthGuard } from './no-auth-guard';
import { ROLE_ACCESS_STRATEGIES, ClienteAccessStrategy } from '../security/role-access.strategy';

describe('NoAuthGuard', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: { isLoggedIn: () => false } },
        { provide: ROLE_ACCESS_STRATEGIES, useClass: ClienteAccessStrategy, multi: true },
      ]
    });
  });

  it('permite el acceso al login cuando no hay sesión', () => {
    expect(TestBed.inject(NoAuthGuard).canActivate()).toBe(true);
  });
});
