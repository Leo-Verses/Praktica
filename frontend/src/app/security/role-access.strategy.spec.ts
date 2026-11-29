import {
  ClienteAccessStrategy, AdministradorAccessStrategy, VentasAccessStrategy,
  CatalogadorAccessStrategy, RoleAccessRegistry
} from './role-access.strategy';

describe('RoleAccessStrategy (OCP)', () => {
  const registry = new RoleAccessRegistry([
    new ClienteAccessStrategy(), new AdministradorAccessStrategy(),
    new VentasAccessStrategy(), new CatalogadorAccessStrategy()
  ]);

  it('redirige cada rol a su página principal', () => {
    expect(registry.forRole('cliente')?.homeRoute).toBe('/index');
    expect(registry.forRole('administrador')?.homeRoute).toBe('/panel');
    expect(registry.forRole('ventas')?.homeRoute).toBe('/panel');
    expect(registry.forRole('catalogador')?.homeRoute).toBe('/panel');
  });

  it('no permite empleados a ventas ni catalogador', () => {
    expect(registry.forRole('ventas')?.canAccess('/empleados')).toBe(false);
    expect(registry.forRole('catalogador')?.canAccess('/empleados')).toBe(false);
    expect(registry.forRole('administrador')?.canAccess('/empleados')).toBe(true);
  });

  it('admite query params sin perder permisos', () => {
    expect(registry.forRole('cliente')?.canAccess('/mis-solicitudes?page=1')).toBe(true);
  });
});
