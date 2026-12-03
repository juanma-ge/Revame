package com.example.revame.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.revame.entity.Videojuego;

public interface VideojuegoRepository extends JpaRepository<Videojuego, Long>{
    
    List<Videojuego> findByTituloContainingIgnoreCase(String titulo);

    List<Videojuego> findBygeneroIgnoreCase(String genero);

}
