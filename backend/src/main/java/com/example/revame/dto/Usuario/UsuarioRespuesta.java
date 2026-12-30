package com.example.revame.dto.Usuario;

import java.time.LocalDateTime;

import com.example.revame.enums.Rol;

public record UsuarioRespuesta(
    Long id,
    String nombre,
    String email,
    String biografia,
    Rol rol,
    LocalDateTime fechaRegistro
) {}
