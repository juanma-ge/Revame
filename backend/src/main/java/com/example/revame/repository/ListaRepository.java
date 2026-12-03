package com.example.revame.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.revame.entity.Lista;

public interface ListaRepository extends JpaRepository<Lista, Long>{
    
    List<Lista> findByUsuarioid(long usuarioId);
    List<Lista> findByNombreContainingIgnoreCase(String nombre);
    List<Lista> findByVideojuegosid(long videojuegoId);

}