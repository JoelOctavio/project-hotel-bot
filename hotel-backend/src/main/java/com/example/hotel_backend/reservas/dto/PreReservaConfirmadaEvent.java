package com.example.hotel_backend.reservas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PreReservaConfirmadaEvent(
        String folio,
        String huesped,
        String habitacionId,
        String tipoHabitacion,
        LocalDate checkin,
        LocalDate checkout,
        int noches,
        BigDecimal total
) {

}
