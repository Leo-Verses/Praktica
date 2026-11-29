package com.praktica.praktica.service;

import com.praktica.praktica.model.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    @Test
    void tokenDeRecuperacionNoSirveParaIniciarSesion() {
        JwtService service = new JwtService();
        ReflectionTestUtils.setField(service, "secretKey", "clave-de-pruebas-para-jwt-con-mas-de-32-caracteres");
        Usuario usuario = new Usuario();
        usuario.setEmail("ana@example.com");
        usuario.setContrasena("hash-original");

        String acceso = service.generateToken(usuario.getEmail());
        String recuperacion = service.generatePasswordResetToken(usuario);
        assertTrue(service.validateToken(acceso));
        assertFalse(service.validateToken(recuperacion));
        assertEquals("ana@example.com", service.verifyPasswordResetToken(recuperacion, usuario));

        usuario.setContrasena("hash-actualizado");
        assertThrows(IllegalArgumentException.class,
                () -> service.verifyPasswordResetToken(recuperacion, usuario));
    }
}
