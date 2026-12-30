package com.example.revame.exception;

import java.util.Map;
import java.util.LinkedHashMap;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ManejadorGlobalException {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> gestionarError(
            ResponseStatusException ex) {

        Map<String, Object> respuesta = new LinkedHashMap<>();

        respuesta.put("estado", ex.getStatusCode().value());
        respuesta.put("mensaje", ex.getReason());

        return ResponseEntity
                .status(ex.getStatusCode())
                .body(respuesta);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> gestionarValidacion(
            MethodArgumentNotValidException ex) {

        Map<String, String> errores = new LinkedHashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
            errores.put(
                error.getField(),
                error.getDefaultMessage()
            )
        );

        Map<String, Object> respuesta = new LinkedHashMap<>();

        respuesta.put("estado", 400);
        respuesta.put("mensaje", "Error de validacion");
        respuesta.put("errores", errores);

        return ResponseEntity.badRequest().body(respuesta);
    }
}
