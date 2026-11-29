import { ApplicationConfig, provideZoneChangeDetection } from '@angular/core';
import { provideRouter } from '@angular/router';
import { routes } from './app.routes';
import { provideHttpClient, withInterceptorsFromDi } from '@angular/common/http';
import { provideAnimationsAsync } from '@angular/platform-browser/animations/async';
import { provideOAuthClient } from 'angular-oauth2-oidc';
import { HTTP_INTERCEPTORS } from '@angular/common/http';
import { TokenInterceptor } from './services/token-interceptor';
import { ROLE_ACCESS_STRATEGIES, ClienteAccessStrategy, AdministradorAccessStrategy, VentasAccessStrategy, CatalogadorAccessStrategy } from './security/role-access.strategy';

export const appConfig: ApplicationConfig = {
  providers: [
    provideZoneChangeDetection({ eventCoalescing: true }),
    provideRouter(routes),
    provideHttpClient(withInterceptorsFromDi()),
    provideOAuthClient(),
    provideAnimationsAsync(),
    { provide: HTTP_INTERCEPTORS, useClass: TokenInterceptor, multi: true },
    { provide: ROLE_ACCESS_STRATEGIES, useClass: ClienteAccessStrategy, multi: true },
    { provide: ROLE_ACCESS_STRATEGIES, useClass: AdministradorAccessStrategy, multi: true },
    { provide: ROLE_ACCESS_STRATEGIES, useClass: VentasAccessStrategy, multi: true },
    { provide: ROLE_ACCESS_STRATEGIES, useClass: CatalogadorAccessStrategy, multi: true },
  ],
};
