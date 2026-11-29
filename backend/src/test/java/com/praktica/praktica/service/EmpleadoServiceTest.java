package com.praktica.praktica.service;

import com.praktica.praktica.dto.CrearEmpleadoRequest;
import com.praktica.praktica.model.Rol;
import com.praktica.praktica.model.Usuario;
import com.praktica.praktica.repository.RolRepository;
import com.praktica.praktica.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class EmpleadoServiceTest {
    @Test
    void registraEmpleadoConHashYRolValido() {
        var usuarios = mock(UsuarioRepository.class);
        var roles = mock(RolRepository.class);
        var encoder = mock(PasswordEncoder.class);
        var servicio = new EmpleadoService(new EmpleadoValidator(), roles, usuarios, encoder);
        Rol rol = new Rol("ventas", "Ventas");
        when(roles.findByIdRol(3)).thenReturn(Optional.of(rol));
        when(encoder.encode("Password123456")).thenReturn("$2a$hash-test");
        when(usuarios.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario result = servicio.crearEmpleado(new CrearEmpleadoRequest(
                " Ana ", "Perez", "ana@example.com", "Password123456", new CrearEmpleadoRequest.RolRequest(3)));

        assertEquals("Ana", result.getNombre());
        assertEquals("$2a$hash-test", result.getContrasena());
        assertEquals("ventas", result.getRol().getNombreRol());
        verify(usuarios).save(any(Usuario.class));
    }

    @Test
    void noGuardaEmpleadoConEmailDuplicado() {
        var usuarios = mock(UsuarioRepository.class);
        var roles = mock(RolRepository.class);
        var encoder = mock(PasswordEncoder.class);
        Rol rol = new Rol("ventas", "Ventas");
        when(roles.findByIdRol(3)).thenReturn(Optional.of(rol));
        when(usuarios.findByEmail("ana@example.com")).thenReturn(new Usuario());
        var servicio = new EmpleadoService(new EmpleadoValidator(), roles, usuarios, encoder);

        assertThrows(IllegalArgumentException.class, () -> servicio.crearEmpleado(
                new CrearEmpleadoRequest("Ana", "Perez", "ana@example.com", "Password123456", new CrearEmpleadoRequest.RolRequest(3))));
        verify(usuarios, never()).save(any());
    }
}
