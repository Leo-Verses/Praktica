import { Injectable, InjectionToken, Inject } from '@angular/core';

/** Contrato extensible: cada rol define su ruta inicial y las rutas autorizadas. */
export interface RoleAccessStrategy {
  readonly role: string;
  readonly homeRoute: string;
  canAccess(url: string): boolean;
}

export const ROLE_ACCESS_STRATEGIES = new InjectionToken<RoleAccessStrategy[]>(
  'ROLE_ACCESS_STRATEGIES'
);

abstract class RouteBasedStrategy implements RoleAccessStrategy {
  protected constructor(
    public readonly role: string,
    public readonly homeRoute: string,
    private readonly allowedRoutes: ReadonlySet<string>
  ) {}

  canAccess(url: string): boolean {
    const path = url.split('?')[0].split('#')[0];
    return this.allowedRoutes.has(path);
  }
}

@Injectable()
export class ClienteAccessStrategy extends RouteBasedStrategy {
  constructor() {
    super('cliente', '/index', new Set(['/index', '/solicitar', '/chat', '/mis-solicitudes', '/soporte']));
  }
}

@Injectable()
export class AdministradorAccessStrategy extends RouteBasedStrategy {
  constructor() {
    super('administrador', '/panel', new Set([
      '/panel', '/empleados', '/chat-atencion', '/pagos', '/inventario', '/dashboard'
    ]));
  }
}

const STAFF_ROUTES = new Set(['/dashboard', '/chat-atencion', '/pagos', '/panel']);

@Injectable()
export class VentasAccessStrategy extends RouteBasedStrategy {
  constructor() { super('ventas', '/panel', STAFF_ROUTES); }
}

@Injectable()
export class CatalogadorAccessStrategy extends RouteBasedStrategy {
  constructor() { super('catalogador', '/panel', STAFF_ROUTES); }
}

/** El registro se amplía mediante providers, sin editar login ni el guard. */
@Injectable({ providedIn: 'root' })
export class RoleAccessRegistry {
  private readonly strategies: ReadonlyMap<string, RoleAccessStrategy>;

  constructor(@Inject(ROLE_ACCESS_STRATEGIES) availableStrategies: RoleAccessStrategy[]) {
    this.strategies = new Map(availableStrategies.map(strategy => [strategy.role, strategy]));
  }

  forRole(role: unknown): RoleAccessStrategy | undefined {
    return typeof role === 'string' ? this.strategies.get(role.toLowerCase()) : undefined;
  }
}
