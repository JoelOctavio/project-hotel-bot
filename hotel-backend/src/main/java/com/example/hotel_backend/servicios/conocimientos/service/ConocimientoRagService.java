package com.example.hotel_backend.servicios.conocimientos.service;

import com.example.hotel_backend.servicios.conocimientos.dto.PreguntaItem;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConocimientoRagService {

    private final VectorStore vectorStore;
    private final ObjectMapper objectMapper;

    public void inicializarBaseConocimiento() throws Exception {
        List<Document> existentes = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query("Hotel Cielo")
                        .topK(1)
                        .build()
        );

        if (existentes != null && !existentes.isEmpty()) {
            log.info("ℹLa base de conocimiento RAG en PGVector ya se encuentra indexada.");
            return;
        }

        ClassPathResource resource = new ClassPathResource("data/conocimiento-hotel.json");
        try (InputStream is = resource.getInputStream()) {
            List<PreguntaItem> preguntas = objectMapper.readValue(is, new TypeReference<>() {});

            List<Document> documentos = preguntas.stream()
                    .map(pregunta -> {
                        String textoIndexado = String.format(
                                "Categoría: %s | Pregunta: %s | Respuesta oficial (Base de Conocimiento de Hotel Cielo): %s",
                                pregunta.categoria(), pregunta.pregunta(), pregunta.respuesta()
                        );
                        return new Document(
                                textoIndexado,
                                Map.of(
                                        "categoria", pregunta.categoria(),
                                        "fuente", "Base de Conocimiento Oficial - Hotel Cielo"
                                )
                        );
                    })
                    .toList();

            vectorStore.add(documentos);
            log.info("Se indexaron {} documentos en PGVector para el módulo RAG.", documentos.size());
        }
    }


    public QuestionAnswerAdvisor obtenerQuestionAnswerAdvisor() {
        return QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(SearchRequest.builder()
                        .topK(3)
                        .similarityThreshold(0.55)
                        .build())
                .build();
    }
}
