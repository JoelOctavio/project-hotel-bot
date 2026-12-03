package com.example.hotel_backend.config;

import com.example.hotel_backend.reservas.dto.ReservaInfo;

public record ChatStreamResponse(
    String token,
    ReservaInfo reserva,
    boolean sesionCerrada
) {

    public static ChatStreamResponse texto(String token) {

        return new ChatStreamResponse(token, null, false);
    }

    public static ChatStreamResponse cierreConReserva(ReservaInfo reserva){

        return new ChatStreamResponse("", reserva, true);
    }

}
