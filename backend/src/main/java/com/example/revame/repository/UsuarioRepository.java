package com.example.revame.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.revame.entity.Usuario;


 
public interface UsuarioRepository extends JpaRepository<Usuario, Long>{
    
    Optional<Usuario> findByEmail(String email);
    Optional<Usuario> findByNombre(String nombre);
    boolean existsByEmail(String email);
    boolean existsByNombre(String Nombre);
}
