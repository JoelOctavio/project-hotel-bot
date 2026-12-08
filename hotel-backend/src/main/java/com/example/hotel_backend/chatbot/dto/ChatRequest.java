package com.example.hotel_backend.chatbot.dto;

import jakarta.validation.constraints.NotBlank;

public record ChatRequest(

    @NotBlank(message = "El conversationId es obligatorio")
    String conversationId,

    @NotBlank(message = "el mensaje no puede estar vacio")
    String mensaje
) {

}
