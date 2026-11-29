# Prakticá — Entrega final: cambios SRP, OCP y seguridad

**Origen:** ZIP `Praktica-develop.zip`, versión declarada 1.2.0.
**Versión de trabajo:** 1.3.0 local, sin publicación automática en GitHub.

## 1. SRP (backend)

- `backend/src/main/java/com/praktica/praktica/service/EmpleadoValidator.java`: valida
  nombres, apellidos, email presente, rol de empleado y política de contraseña.
- `backend/src/main/java/com/praktica/praktica/service/EmpleadoService.java`: orquesta la
  búsqueda del rol, la comprobación de correos duplicados, BCrypt y la persistencia transaccional.
- `EmpleadoController.java`: recibe el DTO, delega en el servicio y devuelve únicamente
  id y correo del empleado creado.
- `UsuarioService.java`: se eliminó la implementación duplicada de `registrarEmpleado`.

El contrato JSON `/api/empleados/crear` no cambia. Se valida el rol mediante el nombre
real de la tabla, no por asumir que todos los entornos usan los mismos IDs.

## 2. OCP (frontend)

- `frontend/src/app/security/role-access.strategy.ts`: interfaz y cuatro estrategias.
- `frontend/src/app/app.config.ts`: proveedores de estrategias (registro extensible).
- `frontend/src/app/pages/login/login.ts`: redirección por estrategia (email y Google).
- `frontend/src/app/guards/role-guard.ts`: autorización centralizada de rutas.
- `frontend/src/app/guards/no-auth-guard.ts`: redirección al inicio correcto según rol.
- `frontend/src/app/administracion/menu.config.ts` y seis componentes del panel:
  ocultamiento de opciones de menú siguiendo las mismas reglas.

Para incorporar un rol nuevo: definir una estrategia, registrarla en `app.config.ts`,
agregar la ruta/pantalla correspondiente y sus permisos en backend. No se requiere
modificar los `if/else` de `login.ts` ni `role-guard.ts`.

## 3. Seguridad: recuperación de contraseñas

**Problema anterior:** `PUT /api/usuarios/recuperar-contrasena` aceptaba email y nueva
contraseña sin prueba de titularidad.

**Flujo nuevo:**

1. `POST /api/usuarios/solicitar-recuperacion` con `{ "email": "..." }`.
   Responde genéricamente para no revelar cuentas registradas.
2. Con SMTP configurado, se envía al titular un enlace válido por 15 minutos.
   El enlace usa un JWT firmado con `purpose=password-reset` y huella del hash
   actual de la contraseña; el fragmento de URL evita enviar el token al servidor web.
3. `PUT /api/usuarios/recuperar-contrasena` exige
   `{ "token": "...", "nuevaContrasena": "..." }`.
   El servidor verifica firma, finalidad, caducidad y huella del hash antes de
   modificar la contraseña. Una vez cambiada, el enlace deja de ser válido.
4. El JWT normal exige `purpose=access`; el token de recuperación no sirve
   para acceder a endpoints protegidos.

Se añadió `spring-boot-starter-mail` al `pom.xml` y documentación de SMTP al README.
**Requiere configurar correo real para probar el envío; sin SMTP no se envía nada.**

Protecciones adicionales: el backend exige Administrador al editar empleados y
no devuelve hashes BCrypt al serializar `Usuario` a JSON.

## 4. Comprobaciones realizadas en este entorno

- Inspección de los **60 archivos `.ts`** con el analizador sintáctico de TypeScript:
  **0 errores de sintaxis**.
- Ejecución aislada de las estrategias TypeScript: **6 comprobaciones correctas**
  (rutas por rol, permisos y parámetros de consulta).
- Compilación aislada real con `javac` de `EmpleadoValidator`, `EmpleadoService` y el DTO,
  con sustitutos mínimos para las dependencias de Spring: **correcta**.
- Ejecución aislada de la lógica SRP: **4 comprobaciones correctas**
  (hash delegado, nombre normalizado, correo duplicado, contraseña corta y rol inválido).
- Se agregaron pruebas JUnit para SRP y JWT y pruebas Jasmine para las estrategias.
  **Están incluidas, pero no ejecutadas en un build completo.**

### Limitación de validación

No se pudo ejecutar `mvn test` ni la compilación completa Angular:
Maven Wrapper no pudo descargar Maven y `npm ci --offline` no encontró
las dependencias Angular en la caché. Tampoco se dispone de MySQL ni de SMTP
configurados en este entorno. **No se afirma haber probado el funcionamiento
integrado ni la entrega de correos.**

## 5. Pruebas pendientes para la máquina del equipo

- Backend: `cd backend && ./mvnw test` (o `mvn test`).
- Frontend: `cd frontend && npm ci && npm run build && npm test`.
- Importar `database/praktica_db.sql` en un esquema de prueba; comprobar tablas,
  relaciones y datos necesarios. El ZIP no incluye credenciales ni datos personales.
- Arrancar backend y frontend con `JWT_SECRET` y conexión MySQL correctos.
- Probar alta de empleado y recuperación por correo con SMTP configurado.
- Probar regresión de login, permisos, pedidos, pagos y chat.
- Proteger el repositorio con PR, revisión y evidencias del cambio.

En una publicación real deberán añadirse rate limiting, monitorización del envío
SMTP, revisión integral de autorizaciones de los demás endpoints y pruebas de
seguridad adicionales. No se ha afirmado que esos trabajos estén completados.
