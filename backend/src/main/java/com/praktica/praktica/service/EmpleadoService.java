package com.praktica.praktica.service;

import com.praktica.praktica.dto.CrearEmpleadoRequest;
import com.praktica.praktica.model.Rol;
import com.praktica.praktica.model.Usuario;
import com.praktica.praktica.repository.RolRepository;
import com.praktica.praktica.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Coordina exclusivamente la creación de empleados (SRP). */
@Service
public class EmpleadoService {
    private final EmpleadoValidator validator;
    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public EmpleadoService(EmpleadoValidator validator, RolRepository rolRepository,
                           UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.validator = validator;
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario crearEmpleado(CrearEmpleadoRequest request) {
        validator.validarSolicitud(request);

        Rol rol = rolRepository.findByIdRol(request.rol().idRol())
                .orElseThrow(() -> new IllegalArgumentException("Rol no encontrado"));
        validator.validarRol(rol);

        String email = request.email().trim();
        if (usuarioRepository.findByEmail(email) != null) {
            throw new IllegalArgumentException("El correo ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(request.nombre().trim());
        usuario.setApellido(request.apellido().trim());
        usuario.setEmail(email);
        usuario.setRol(rol);
        usuario.setEstado("desconectado");
        usuario.setContrasena(passwordEncoder.encode(request.contrasena()));
        return usuarioRepository.save(usuario);
    }
}
