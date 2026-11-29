package com.praktica.praktica.service;

import com.praktica.praktica.dto.CrearEmpleadoRequest;
import com.praktica.praktica.model.Rol;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmpleadoValidatorTest {
    private final EmpleadoValidator validator = new EmpleadoValidator();

    @Test
    void aceptaSolicitudCorrecta() {
        assertDoesNotThrow(() -> validator.validarSolicitud(
                new CrearEmpleadoRequest("Ana", "Rojas", "ana@example.com", "Contrasena1234", new CrearEmpleadoRequest.RolRequest(2))));
    }

    @Test
    void rechazaContrasenaCorta() {
        assertThrows(IllegalArgumentException.class, () -> validator.validarSolicitud(
                new CrearEmpleadoRequest("Ana", "Rojas", "ana@example.com", "123456", new CrearEmpleadoRequest.RolRequest(2))));
    }

    @Test
    void rechazaRolCliente() {
        Rol cliente = new Rol("cliente", "Cliente");
        assertThrows(IllegalArgumentException.class, () -> validator.validarRol(cliente));
    }
}
