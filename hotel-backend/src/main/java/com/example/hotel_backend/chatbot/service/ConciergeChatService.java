package com.example.hotel_backend.chatbot.service;

import com.example.hotel_backend.chatbot.dto.SolicitudReserva;
import com.example.hotel_backend.chatbot.dto.ChatRequest;
import com.example.hotel_backend.chatbot.dto.ChatStreamResponse;

import com.example.hotel_backend.servicios.conocimientos.service.ConocimientoRagService;
import com.example.hotel_backend.habitaciones.service.HabitacionService;
import com.example.hotel_backend.habitaciones.dto.HabitacionInfo;
import com.example.hotel_backend.reservas.dto.ReservaInfo;
import com.example.hotel_backend.reservas.service.ReservaService;
import com.example.hotel_backend.reservas.model.Reserva;
import com.example.hotel_backend.habitaciones.model.Habitacion;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConciergeChatService {

    private final ChatClient chatClient;
    private final ChatMemory chatMemory;
    private final HabitacionService habitacionService;
    private final ReservaService reservaService;
    private final ConocimientoRagService conocimientoRagService;

    @Value("classpath:prompts/system-concierge.st")
    private Resource systemPromptResource;

    @Value("classpath:prompts/clasificador-intencion.st")
    private Resource clasificadorPromptResource;

    @Value("classpath:prompts/flujo-disponibilidad.st")
    private Resource disponibilidadPromptResource;

    @Value("classpath:prompts/flujo-confirmacion.st")
    private Resource confirmacionPromptResource;

    @Value("classpath:prompts/flujo-consulta-general.st")
    private Resource consultaGeneralPromptResource;

    public Flux<ChatStreamResponse> procesarMensajeStream(ChatRequest request) {
        String conversationId = request.conversationId();
        String mensajeUsuario = request.mensaje();

        SolicitudReserva solicitud = extraerDatosSolicitud(conversationId, mensajeUsuario);
        log.info("Intención detectada: {} | Datos extraídos: {}", solicitud.intencion(), solicitud);

        String intencion = solicitud.intencion() != null
                ? solicitud.intencion().toUpperCase()
                : "CONSULTA_GENERAL";

        if ("CONFIRMAR_RESERVA".equals(intencion) || Boolean.TRUE.equals(solicitud.confirmado())) {
            return ejecutarFlujoConfirmacion(conversationId, mensajeUsuario, solicitud);
        }

        if ("CONSULTAR_DISPONIBILIDAD".equals(intencion) || solicitud.tipoHabitacion() != null) {
            return ejecutarFlujoDisponibilidad(conversationId, mensajeUsuario, solicitud);
        }

        return ejecutarFlujoConsultaGeneral(conversationId, mensajeUsuario);
    }


    private SolicitudReserva extraerDatosSolicitud(String conversationId, String mensajeUsuario) {
        String historial = formatearHistorialReciente(conversationId);
        try {
            SolicitudReserva extraida = chatClient.prompt()
                    .user(u -> u.text(clasificadorPromptResource)
                            .param("fecha_actual", LocalDate.now().toString())
                            .param("historial_conversacion", historial)
                            .param("mensaje_usuario", mensajeUsuario))
                    .call()
                    .entity(SolicitudReserva.class);

            return extraida != null
                    ? extraida
                    : new SolicitudReserva("CONSULTA_GENERAL", null, null, null, null, null, false);
        } catch (Exception e) {
            log.warn("No se pudo parsear SolicitudReserva estructurada, aplicando fallback a consulta general: {}", e.getMessage());
            return new SolicitudReserva("CONSULTA_GENERAL", null, null, null, null, null, false);
        }
    }


    private Flux<ChatStreamResponse> ejecutarFlujoDisponibilidad(
            String conversationId, String mensajeUsuario, SolicitudReserva solicitud) {

        String tipoBuscado = (solicitud.tipoHabitacion() != null && !solicitud.tipoHabitacion().isBlank())
                ? solicitud.tipoHabitacion()
                : "Estándar";

        LocalDate checkin = parsearFechaSegura(solicitud.checkin(), LocalDate.now().plusDays(1));
        LocalDate checkoutBase = parsearFechaSegura(solicitud.checkout(), checkin.plusDays(1));
        LocalDate checkout = checkoutBase.isAfter(checkin) ? checkoutBase : checkin.plusDays(1);
        int noches = (int) ChronoUnit.DAYS.between(checkin, checkout);

        Optional<HabitacionInfo> disponibleOpt = habitacionService.obtenerDisponiblesPorTipo(tipoBuscado);
        String estadoDb;

        if (disponibleOpt.isPresent()) {
            HabitacionInfo h = disponibleOpt.get();
            BigDecimal total = h.precioNoche().multiply(BigDecimal.valueOf(noches));
            estadoDb = String.format(
                    "DISPONIBLE: Habitación %s (%s). Características: %s. Precio por noche: $%s MXN. Total por %d noches: $%s MXN.",
                    h.id(), h.tipo(), h.caracteristicas(), h.precioNoche(), noches, total
            );
        } else {
            Optional<HabitacionInfo> alternativaOpt = habitacionService.obtenerAlternativa(tipoBuscado);
            if (alternativaOpt.isPresent()) {
                HabitacionInfo alt = alternativaOpt.get();
                BigDecimal totalAlt = alt.precioNoche().multiply(BigDecimal.valueOf(noches));
                estadoDb = String.format(
                        "NO DISPONIBLE el tipo '%s'. ALTERNATIVA DISPONIBLE MÁS CERCANA: Habitación %s (%s). Características: %s. Precio por noche: $%s MXN. Total por %d noches: $%s MXN.",
                        tipoBuscado, alt.id(), alt.tipo(), alt.caracteristicas(), alt.precioNoche(), noches, totalAlt
                );
            } else {
                estadoDb = "SIN DISPONIBILIDAD en ninguna categoría del hotel actualmente.";
            }
        }

        return chatClient.prompt()
                .system(systemPromptResource)
                .user(u -> u.text(disponibilidadPromptResource)
                        .param("tipo_solicitado", tipoBuscado)
                        .param("checkin", checkin.toString())
                        .param("checkout", checkout.toString())
                        .param("noches", noches)
                        .param("estado_disponibilidad", estadoDb))
                .advisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        conocimientoRagService.obtenerQuestionAnswerAdvisor()
                )
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .stream()
                .content()
                .map(ChatStreamResponse::texto);
    }


    private Flux<ChatStreamResponse> ejecutarFlujoConfirmacion(
            String conversationId, String mensajeUsuario, SolicitudReserva solicitud) {

        boolean faltanDatos = solicitud.nombreHuesped() == null || solicitud.nombreHuesped().isBlank()
                || solicitud.tipoHabitacion() == null || solicitud.tipoHabitacion().isBlank()
                || solicitud.checkin() == null || solicitud.checkout() == null;

        if (faltanDatos) {
            String avisoFaltantes = String.format(
                    "FALTAN DATOS para confirmar. Datos actuales -> Huésped: %s, Habitación: %s, Check-in: %s, Check-out: %s.",
                    solicitud.nombreHuesped(), solicitud.tipoHabitacion(), solicitud.checkin(), solicitud.checkout()
            );
            return chatClient.prompt()
                    .system(systemPromptResource)
                    .user(u -> u.text(confirmacionPromptResource)
                            .param("resultado_operacion", avisoFaltantes))
                    .advisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                    .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                    .stream()
                    .content()
                    .map(ChatStreamResponse::texto);
        }

        Optional<HabitacionInfo> habitacionOpt = habitacionService.obtenerDisponiblesPorTipo(solicitud.tipoHabitacion());
        if (habitacionOpt.isEmpty()) {
            return ejecutarFlujoDisponibilidad(conversationId, mensajeUsuario, solicitud);
        }

        LocalDate checkin = parsearFechaSegura(solicitud.checkin(), LocalDate.now().plusDays(1));
        LocalDate checkout = parsearFechaSegura(solicitud.checkout(), checkin.plusDays(1));

        ReservaInfo reservaConfirmada = reservaService.confirmarPreReserva(
                solicitud.nombreHuesped().trim(),
                habitacionOpt.get().id(),
                checkin,
                checkout
        );

        String detalleConfirmacion = String.format(
                "CONFIRMADA CON ÉXITO. Folio: #%s | Huésped: %s | Habitación: %s (%s) | Check-in: %s | Check-out: %s | Noches: %d | Total: $%s MXN.",
                reservaConfirmada.folio(),
                reservaConfirmada.huesped(),
                reservaConfirmada.habitacionId(),
                reservaConfirmada.tipoHabitacion(),
                reservaConfirmada.checkin(),
                reservaConfirmada.checkout(),
                reservaConfirmada.noches(),
                reservaConfirmada.total()
        );

        return chatClient.prompt()
                .system(systemPromptResource)
                .user(u -> u.text(confirmacionPromptResource)
                        .param("resultado_operacion", detalleConfirmacion))
                .advisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .stream()
                .content()
                .map(ChatStreamResponse::texto)
                .concatWith(Flux.defer(() -> {
                    chatMemory.clear(conversationId);
                    return Flux.just(ChatStreamResponse.cierreConReserva(reservaConfirmada));
                }));
    }


    private Flux<ChatStreamResponse> ejecutarFlujoConsultaGeneral(String conversationId, String mensajeUsuario) {
        return chatClient.prompt()
                .system(systemPromptResource)
                .user(u -> u.text(consultaGeneralPromptResource)
                        .param("mensaje_usuario", mensajeUsuario))
                .advisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        conocimientoRagService.obtenerQuestionAnswerAdvisor()
                )
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .stream()
                .content()
                .map(ChatStreamResponse::texto);
    }


    private String formatearHistorialReciente(String conversationId) {
        List<Message> mensajes = chatMemory.get(conversationId);
        if (mensajes == null || mensajes.isEmpty()) {
            return "Sin mensajes previos (inicio de conversación).";
        }
        return mensajes.stream()
                .skip(Math.max(0, mensajes.size() - 6))
                .map(m -> m.getMessageType().name() + ": " + m.getText())
                .collect(Collectors.joining("\n"));
    }

    private LocalDate parsearFechaSegura(String fechaIso, LocalDate porDefecto) {
        if (fechaIso == null || fechaIso.isBlank()) {
            return porDefecto;
        }
        try {
            return LocalDate.parse(fechaIso.trim());
        } catch (DateTimeParseException e) {
            return porDefecto;
        }
    }
}
