package com.papeleria.repository;

import com.papeleria.model.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MovimientoRepository extends JpaRepository<Movimiento, Integer> {

    // Todos los movimientos ordenados por fecha
    List<Movimiento> findAllByOrderByFechaDesc();

    // Últimos movimientos (para la tabla del dashboard)
    List<Movimiento> findTop10ByOrderByFechaDesc();

    // Total de ventas del día (salidas de hoy)
    @Query("SELECT COALESCE(SUM(m.cantidad * p.precio), 0) " +
           "FROM Movimiento m JOIN m.producto p " +
           "WHERE m.tipo = 'SALIDA' AND CAST(m.fecha AS date) = CURRENT_DATE")
    java.math.BigDecimal calcularVentasHoy();
}
