package com.example.hotel_backend.chatbot.dto;

public record SolicitudReserva(
    String intencion,
    String nombreHuesped,
    String tipoHabitacion,
    String checkin,
    String checkout,
    Integer numPersonas,
    Boolean confirmado
) {

}
