package com.example.hotel_backend.chatbot.controller;

import com.example.hotel_backend.chatbot.dto.ChatRequest;
import com.example.hotel_backend.chatbot.dto.ChatStreamResponse;
import com.example.hotel_backend.chatbot.service.ConciergeChatService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ConciergeChatService conciergeChatService;

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ChatStreamResponse> chatStream(@Valid @RequestBody ChatRequest request){
        return conciergeChatService.procesarMensajeStream(request);
    }
}
