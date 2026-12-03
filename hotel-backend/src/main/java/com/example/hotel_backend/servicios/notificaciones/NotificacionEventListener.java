package com.example.hotel_backend.servicios.notificaciones;

import com.example.hotel_backend.reservas.dto.PreReservaConfirmadaEvent;

import lombok.extern.slf4j.Slf4j;

import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class NotificacionEventListener {

    @ApplicationModuleListener
    public void onPreReservaConfirmada(PreReservaConfirmadaEvent evento) {
        log.info("[Módulo Notificación - Hilo: {}] Enviando correo de confirmación al huésped {} | Folio: #{} | Habitación: {} ({}) | Check-in: {} | Check-out: {} | Total: ${}",
                Thread.currentThread().getName(),
                evento.huesped(),
                evento.folio(),
                evento.habitacionId(),
                evento.tipoHabitacion(),
                evento.checkin(),
                evento.checkout(),
                evento.total());
    }

}
