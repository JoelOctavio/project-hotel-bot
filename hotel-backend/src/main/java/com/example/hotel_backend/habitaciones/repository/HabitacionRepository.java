package com.example.hotel_backend.habitaciones.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.hotel_backend.habitaciones.model.Habitacion;

import java.util.List;
public interface HabitacionRepository extends JpaRepository<Habitacion, String> {

    List<Habitacion> findByTipoIgnoreCaseAndDisponibleTrue(String tipo);

    List<Habitacion> findByDisponibleTrue();

    List<Habitacion> findByTipoIgnoreCase(String tipo);
}
