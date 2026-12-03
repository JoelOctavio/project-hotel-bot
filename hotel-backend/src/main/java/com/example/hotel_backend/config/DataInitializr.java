package com.example.hotel_backend.config;

import com.example.hotel_backend.habitaciones.dto.HabitacionInfo;
import com.example.hotel_backend.habitaciones.service.HabitacionService;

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
    private final ObjectMapper objectMapper;

    @Override
    public void run(String... args) throws Exception {
        cargarHabitacionesIniciales();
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
}
