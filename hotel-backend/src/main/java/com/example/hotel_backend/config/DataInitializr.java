package com.example.hotel_backend.config;

import com.example.hotel_backend.habitaciones.dto.HabitacionInfo;
import com.example.hotel_backend.habitaciones.service.HabitacionService;
import com.example.hotel_backend.reservas.service.ReservaService;
import com.example.hotel_backend.reservas.dto.ReservaInfo;
import com.example.hotel_backend.servicios.conocimientos.service.ConocimientoRagService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializr implements CommandLineRunner{

    private final HabitacionService habitacionService;
    private final ReservaService reservaService;
    private final ConocimientoRagService conocimientoRagService;
    private final ObjectMapper objectMapper;

    @Override
    public void run(String... args) throws Exception {
        cargarHabitacionesIniciales();
        cargarReservasIniciales();
        conocimientoRagService.inicializarBaseConocimiento();
    }

    private void cargarHabitacionesIniciales() throws Exception{
        if (habitacionService.contarHabitaciones() == 0){
            ClassPathResource resource = new ClassPathResource("data/habitaciones.json");
            try (InputStream input = resource.getInputStream()) {
                List<HabitacionInfo> habitaciones = objectMapper.readValue(input, new TypeReference<>() {});
                habitacionService.guardarLoteInicial(habitaciones);
                log.info("Se cargaron {} habitaciones iniciales de data/habitaciones.json a Postgres", habitaciones.size());
            }
        }
    }

    private void cargarReservasIniciales() throws Exception {
        if (reservaService.contarReservas() == 0) {
            ClassPathResource resource = new ClassPathResource("data/reservas.json");
            try (InputStream is = resource.getInputStream()) {
                List<ReservaInfo> reservas = objectMapper.readValue(is, new TypeReference<>() {});
                reservaService.guardarLoteInicial(reservas);
                log.info("Se cargaron {} reservas iniciales desde data/reservas.json a PostgreSQL.", reservas.size());
            }
        }
    }
}
