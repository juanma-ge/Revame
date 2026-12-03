package com.example.revame.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.revame.entity.Resenia;

public interface ReseniaRepository extends JpaRepository<Resenia, Long>{
    
    List<Resenia> findByUsuarioId(Long usuarioId);
    List<Resenia> findByVideojuegoId(Long usuarioId);
    List<Resenia> findByUsuarioIdAndVideojuegoIdOrderByFechaCreacionDesc(Long usuarioId, Long videojuegoId);
    List<Resenia> findByUsuarioIdAndRejugadotrue(Long usuarioId);

}
