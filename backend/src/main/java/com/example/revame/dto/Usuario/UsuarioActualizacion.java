package com.example.revame.dto.Usuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioActualizacion(

    @NotBlank
    @Size(min = 3, max = 30)
    String nombre,

    @Size(max = 250)
    String biografia

) {}
