package com.example.hotel_backend.habitaciones.service;

import com.example.hotel_backend.habitaciones.dto.HabitacionInfo;
import com.example.hotel_backend.habitaciones.model.Habitacion;
import com.example.hotel_backend.habitaciones.repository.HabitacionRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class HabitacionService {

    private final HabitacionRepository habitacionRepository;


    private HabitacionInfo toInfo(Habitacion h){
        return new HabitacionInfo(
            h.getId(),
            h.getTipo(),
            h.getPrecioNoche(),
            h.getDisponible(),
            h.getCaracteristicas()
        );
    }

    @Transactional(readOnly = true)
    public List<HabitacionInfo> obtenerTodas(){
        return habitacionRepository.findAll().stream()
        .map(this::toInfo)
        .toList();
    }

    @Transactional(readOnly = true)
    public List<HabitacionInfo> otenerDisponibles(){
        return habitacionRepository.findByDisponibleTrue().stream()
        .map(this::toInfo)
        .toList();
    }

    @Transactional(readOnly = true)
    public Optional<HabitacionInfo> obtenerDisponiblesPorTipo(String tipo){
        return habitacionRepository.findByTipoIgnoreCaseAndDisponibleTrue(tipo).stream()
        .findFirst()
        .map(this::toInfo);

    }

    @Transactional(readOnly = true)
    public Optional<HabitacionInfo> obtenerPorId(String id){
        return habitacionRepository.findById(id)
        .map(this::toInfo);
    }

    @Transactional(readOnly = true)
    public Optional<HabitacionInfo> obtenerAlternativa(String base){
        List<Habitacion> disponibles = habitacionRepository.findByDisponibleTrue();
        if (disponibles.isEmpty()) {
            return Optional.empty();
        }

        BigDecimal precioBase = habitacionRepository.findByTipoIgnoreCase(base).stream()
               .findFirst()
               .map(Habitacion::getPrecioNoche)
               .orElse(BigDecimal.ZERO);
        
        return disponibles.stream()
                .filter(h -> h.getPrecioNoche().compareTo(precioBase) >= 0)
                .min(Comparator.comparing(Habitacion::getPrecioNoche))
                .or(() -> disponibles.stream()
                         .min(Comparator.comparing(h -> h.getPrecioNoche().subtract(precioBase).abs())))
                .map(this::toInfo);        
    }

    @Transactional(readOnly = true)
    public void marcarOcupada(String hID){
        Habitacion habitacion = habitacionRepository.findById(hID)
                .orElseThrow(() -> new IllegalArgumentException("Habitacion no encontrada" + hID));
        habitacion.setDisponible(false);
        habitacionRepository.save(habitacion);        
    }

    @Transactional(readOnly = true)
    public void guardarLoteInicial(List<HabitacionInfo> lote){
        List<Habitacion> habitaciones = lote.stream()
                .map(info -> Habitacion.builder()
                        .id(info.id())
                        .tipo(info.tipo())
                        .precioNoche(info.precioNoche())
                        .disponible(info.disponible())
                        .caracteristicas(info.caracteristicas())
                        .build())
                .toList();
        habitacionRepository.saveAll(habitaciones);
    }

    @Transactional(readOnly = true)
    public long contarHabitaciones(){
        return habitacionRepository.count();
    }
}
