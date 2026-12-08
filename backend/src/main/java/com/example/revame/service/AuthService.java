package com.example.revame.service;

import com.example.revame.entity.Usuario;
import com.example.revame.enums.Rol;
import com.example.revame.repository.UsuarioRepository;
import com.example.revame.dto.auth.RegisterRequest;
import com.example.revame.dto.auth.LoginRequest;
import com.example.revame.dto.auth.AuthResponse;
import com.example.revame.security.JwtServicio;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtServicio jwtServicio;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtServicio jwtServicio,
            AuthenticationManager authenticationManager) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtServicio = jwtServicio;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse registrar(RegisterRequest peticion) {

        comprobarLongitudPassword(peticion.getPassword());

        if (usuarioRepository.existsByEmail(peticion.getEmail())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El email ya esta registrado"
            );
        }

        if (usuarioRepository.existsByNombre(peticion.getNombre())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El nombre de usuario ya esta registrado"
            );
        }

        Usuario usuario = new Usuario();

        usuario.setNombre(peticion.getNombre());
        usuario.setEmail(peticion.getEmail());

        usuario.setPassword(
            passwordEncoder.encode(peticion.getPassword())
        );

        usuario.setRol(Rol.USER);

        usuarioRepository.save(usuario);

        String token = jwtServicio.generarToken(usuario.getEmail());

        return new AuthResponse(token, "Bearer");
    }

    // Iniciar sesion
    public AuthResponse login(LoginRequest peticion) {

        comprobarLongitudPassword(peticion.getPassword());

        try {

            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    peticion.getEmail(),
                    peticion.getPassword()
                )
            );

        } catch (AuthenticationException e) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Credenciales incorrectas"
            );
        }

        String token = jwtServicio.generarToken(peticion.getEmail());

        return new AuthResponse(token, "Bearer");
    }

    // Comprobar el limite de BCrypt
    private void comprobarLongitudPassword(String password) {

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La password no puede superar los 72 bytes"
            );
        }
    }
}
