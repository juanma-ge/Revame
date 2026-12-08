package com.example.revame.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.cglib.core.Local;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Table(name = "listas") 
@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor
public class Lista {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Size(max = 500)
    @Column(length = 500)
    private String descripcion;

    @NotBlank
    @Size(min = 3, max = 80)
    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @NotNull 
    @ManyToOne(fetch = FetchType.LAZY) 
    @JoinColumn(name = "usuarioId", nullable = false)
    private Usuario usuario;

    @ManyToMany
    @JoinTable(
        name = "videojuego_lista",
        joinColumns = @JoinColumn(name = "listaId"),
        inverseJoinColumns = @JoinColumn(name = "videojuegoId"),
        uniqueConstraints = @UniqueConstraint(
            columnNames = {"listaId", "videojuegoId"}
        )
    )
    
    private List<Videojuego> videojuegos = new ArrayList<>();
}
