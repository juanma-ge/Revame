package com.example.revame.controller;

import java.util.List;

import com.example.revame.service.ReseniaService;
import com.example.revame.dto.Resenia.ReseniaPeticion;
import com.example.revame.dto.Resenia.ReseniaRespuesta;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/resenas")
public class ReseniaControlador {

    private final ReseniaService reseniaServicio;

    public ReseniaControlador(ReseniaService reseniaServicio) {
        this.reseniaServicio = reseniaServicio;
    }

    @PostMapping
    public ResponseEntity<ReseniaRespuesta> crearResenia(
            @Valid @RequestBody ReseniaPeticion peticion,
            Authentication auth) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(reseniaServicio.crearResenia(
                    peticion, auth.getName()
                ));
    }

    @GetMapping
    public ResponseEntity<List<ReseniaRespuesta>> listarResenias() {

        return ResponseEntity.ok(
            reseniaServicio.listarResenias()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReseniaRespuesta> consultarResenia(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            reseniaServicio.consultarResenia(id)
        );
    }

    @GetMapping("/videojuego/{id}")
    public ResponseEntity<List<ReseniaRespuesta>> listarPorVideojuego(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            reseniaServicio.listarPorVideojuego(id)
        );
    }

    @GetMapping("/usuario/{id}")
    public ResponseEntity<List<ReseniaRespuesta>> listarPorUsuario(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            reseniaServicio.listarPorUsuario(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReseniaRespuesta> actualizarResenia(
            @PathVariable Long id,
            @Valid @RequestBody ReseniaPeticion peticion,
            Authentication auth) {

        return ResponseEntity.ok(
            reseniaServicio.actualizarResenia(
                id, peticion, auth.getName()
            )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarResenia(
            @PathVariable Long id,
            Authentication auth) {

        reseniaServicio.eliminarResenia(id, auth.getName());

        return ResponseEntity.noContent().build();
    }
}
