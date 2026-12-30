package com.example.revame.dto.Resenia;

import java.math.BigDecimal;

import jakarta.validation.constraints.*;

public record ReseniaPeticion(

    @NotNull
    @Positive
    Long videojuegoId,

    @NotNull
    @DecimalMin("0.5")
    @DecimalMax("5.0")
    @Digits(integer = 1, fraction = 1)
    BigDecimal puntuacion,

    @Size(max = 2000)
    String texto

) {}
