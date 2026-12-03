package com.example.hotel_backend.reservas.service;

import com.example.hotel_backend.habitaciones.dto.HabitacionInfo;
import com.example.hotel_backend.habitaciones.service.HabitacionService;
import com.example.hotel_backend.reservas.model.Reserva;
import com.example.hotel_backend.reservas.repository.ReservaRepository;
import com.example.hotel_backend.reservas.dto.ReservaInfo;
import com.example.hotel_backend.reservas.dto.PreReservaConfirmadaEvent;

import lombok.RequiredArgsConstructor;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final HabitacionService habitacionService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public ReservaInfo confirmarPreReserva(String huesped, String habitacionId, LocalDate checkin, LocalDate checkout) {
        HabitacionInfo habitacion = habitacionService.obtenerPorId(habitacionId)
                .orElseThrow(() -> new IllegalArgumentException("La habitación " + habitacionId + " no existe."));

        if (!habitacion.disponible()) {
            throw new IllegalStateException("La habitación " + habitacionId + " ya no está disponible.");
        }

        long dias = ChronoUnit.DAYS.between(checkin, checkout);
        int noches = (int) Math.max(1, dias);
        BigDecimal total = habitacion.precioNoche().multiply(BigDecimal.valueOf(noches));

        String nuevoFolio = String.format("R%03d", reservaRepository.count() + 1);

        Reserva reserva = Reserva.builder()
                .folio(nuevoFolio)
                .huesped(huesped)
                .habitacionId(habitacion.id())
                .checkin(checkin)
                .checkout(checkout)
                .noches(noches)
                .total(total)
                .build();

        Reserva guardada = reservaRepository.save(reserva);

        habitacionService.marcarOcupada(habitacion.id());
        
        eventPublisher.publishEvent(new PreReservaConfirmadaEvent(
                guardada.getFolio(),
                guardada.getHuesped(),
                habitacion.id(),
                habitacion.tipo(),
                guardada.getCheckin(),
                guardada.getCheckout(),
                guardada.getNoches(),
                guardada.getTotal()
        ));

        return new ReservaInfo(
                guardada.getFolio(),
                guardada.getHuesped(),
                habitacion.id(),
                habitacion.tipo(),
                guardada.getCheckin(),
                guardada.getCheckout(),
                guardada.getNoches(),
                guardada.getTotal()
        );
    }

    @Transactional
    public void guardarLoteInicial(List<ReservaInfo> lote) {
        List<Reserva> entidades = lote.stream()
                .map(info -> {
                    BigDecimal total = info.total();
                    if (total == null) {
                        total = habitacionService.obtenerPorId(info.habitacionId())
                                .map(h -> h.precioNoche().multiply(BigDecimal.valueOf(info.noches())))
                                .orElse(BigDecimal.ZERO);
                    }
                    return Reserva.builder()
                            .folio(info.folio())
                            .huesped(info.huesped())
                            .habitacionId(info.habitacionId())
                            .checkin(info.checkin())
                            .checkout(info.checkout())
                            .noches(info.noches())
                            .total(total)
                            .build();
                })
                .toList();

        reservaRepository.saveAll(entidades);
    }

    @Transactional(readOnly = true)
    public long contarReservas() {
        return reservaRepository.count();
    }
}
