package com.example.hotel_backend.habitaciones.dto;

public record HabitacionInfo(
    String id,
    String tipo,
    BigDecimal precioNoche,
    Boolean disponible,
    String caracteristicas
) {

}
