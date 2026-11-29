
package com.example.demo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByUsuarioIdOrderByFechaRegistroDesc(Long usuarioId);

    @Query("SELECT r FROM Reserva r WHERE r.usuario.id = :usuarioId ORDER BY r.fechaRegistro DESC")
    List<Reserva> buscarReservasPorUsuario(@Param("usuarioId") Long usuarioId);

    @Query("""
                SELECT COUNT(r) FROM Reserva r
                WHERE r.ruta = :ruta
                AND r.bus = :bus
                AND r.fechaViaje = :fecha
                AND r.horaSalida = :salida
                AND (
                    r.asientos = :asiento
                    OR r.asientos LIKE CONCAT(:asiento, ', %')
                    OR r.asientos LIKE CONCAT('%, ', :asiento, ', %')
                    OR r.asientos LIKE CONCAT('%, ', :asiento)
                )
            """)
    long contarAsientoReservado(
            @Param("ruta") String ruta,
            @Param("bus") String bus,
            @Param("fecha") String fecha,
            @Param("salida") String salida,
            @Param("asiento") String asiento);
}
