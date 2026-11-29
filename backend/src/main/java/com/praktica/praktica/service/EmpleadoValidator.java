package com.praktica.praktica.service;

import com.praktica.praktica.dto.CrearEmpleadoRequest;
import com.praktica.praktica.model.Rol;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Set;

/** Valida datos de entrada y reglas del registro de empleados (SRP). */
@Component
public class EmpleadoValidator {
    private static final Set<String> ROLES_EMPLEADO = Set.of("administrador", "ventas", "catalogador");

    public void validarSolicitud(CrearEmpleadoRequest request) {
        if (request == null || request.nombre() == null || request.nombre().isBlank()
                || request.apellido() == null || request.apellido().isBlank()) {
            throw new IllegalArgumentException("Nombre y apellido son obligatorios");
        }
        if (request.email() == null || request.email().isBlank()) {
            throw new IllegalArgumentException("El correo es obligatorio");
        }
        if (request.rol() == null || request.rol().idRol() == null) {
            throw new IllegalArgumentException("Rol de empleado inválido");
        }
        validarContrasena(request.contrasena());
    }

    public void validarRol(Rol rol) {
        if (rol == null || rol.getNombreRol() == null
                || !ROLES_EMPLEADO.contains(rol.getNombreRol().toLowerCase(java.util.Locale.ROOT))) {
            throw new IllegalArgumentException("Rol de empleado inválido");
        }
    }

    public void validarContrasena(String contrasena) {
        if (contrasena == null || contrasena.length() < 12
                || contrasena.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 12 caracteres y máximo 72 bytes UTF-8");
        }
    }
}
