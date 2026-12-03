package com.example.hotel_backend.habitaciones.dto;

import java.math.BigDecimal;
public record HabitacionInfo(
    String id,
    String tipo,
    BigDecimal precioNoche,
    Boolean disponible,
    String caracteristicas
) {

}
