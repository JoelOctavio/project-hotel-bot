package com.example.hotel_backend.habitaciones.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
@Entity
@Table(name = "habitaciones")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Habitacion {

     @Id
    @Column(length = 10)
    private String id;

    @Column(nullable = false, length = 50)
    private String tipo;

    @Column(name = "precio_noche", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioNoche;

    @Column(nullable = false)
    private Boolean disponible;

    @Column(nullable = false, length = 255)
    private String caracteristicas;
}
