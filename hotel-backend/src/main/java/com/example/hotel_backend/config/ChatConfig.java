package com.example.hotel_backend.config;

import java.beans.BeanProperty;

import javax.swing.SwingContainer;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatConfig {

    @Bean
    public ChatMemory chatMemory(){
        return MessageWindowChatMemory.builder()
        .maxMessages(20)
        .build();
    }

    @Bean
    public ChatClient chatClient(ChatClient.Builder cliente){
        return cliente.build();
    }
}
