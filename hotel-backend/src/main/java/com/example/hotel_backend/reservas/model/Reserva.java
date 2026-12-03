package com.example.hotel_backend.reservas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "reservas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reserva {

    @Id
    @Column(length = 10)
    private String folio;

    @Column(nullable = false, length = 120)
    private String huesped;

    @Column(name = "habitacion_id", nullable = false, length = 10)
    private String habitacionId;

    @Column(nullable = false)
    private LocalDate checkin;

    @Column(nullable = false)
    private LocalDate checkout;

    @Column(nullable = false)
    private Integer noches;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;
}
