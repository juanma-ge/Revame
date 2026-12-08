package com.example.revame.controller;

import java.util.List;

import com.example.revame.service.UsuarioServicio;
import com.example.revame.dto.Usuario.UsuarioActualizacion;
import com.example.revame.dto.Usuario.UsuarioRespuesta;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioControlador {

    private final UsuarioServicio usuarioServicio;

    public UsuarioControlador(UsuarioServicio usuarioServicio) {
        this.usuarioServicio = usuarioServicio;
    }

    @GetMapping
    public ResponseEntity<List<UsuarioRespuesta>> listarUsuarios(
            Authentication auth) {

        return ResponseEntity.ok(
            usuarioServicio.listarUsuarios(auth.getName())
        );
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioRespuesta> consultarPerfil(
            Authentication auth) {

        return ResponseEntity.ok(
            usuarioServicio.consultarPerfil(auth.getName())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioRespuesta> consultarUsuario(
            @PathVariable Long id,
            Authentication auth) {

        return ResponseEntity.ok(
            usuarioServicio.consultarUsuario(id, auth.getName())
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioRespuesta> actualizarUsuario(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioActualizacion peticion,
            Authentication auth) {

        return ResponseEntity.ok(
            usuarioServicio.actualizarUsuario(
                id, peticion, auth.getName()
            )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUsuario(
            @PathVariable Long id,
            Authentication auth) {

        usuarioServicio.eliminarUsuario(id, auth.getName());

        return ResponseEntity.noContent().build();
    }
}
