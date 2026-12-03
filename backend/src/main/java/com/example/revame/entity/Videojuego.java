package com.example.revame.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Table(name = "videojuegos") 
@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor
public class Videojuego {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank 
    @Size(min = 2, max = 100)
    @Column(nullable = false, length = 100)
    private String titulo;

    @Size(max = 2000)
    @Column(length = 2000)
    private String descripcion;

    @Column(nullable = false, length = 80) 
    @NotBlank 
    @Size(max = 80)
    private String genero;

    @NotNull
    @Column(length = 500)
    private LocalDate fechaLanzamiento;

    @Size(max = 500)
    @Column(length = 500)
    private String portada;

    @OneToMany(mappedBy = "videojuego", cascade = CascadeType.ALL)
    private List<Resenia> resenas = new ArrayList<>();

    @ManyToMany(mappedBy = "videojuegos")
    private List<Lista> listas = new ArrayList<>();
}
