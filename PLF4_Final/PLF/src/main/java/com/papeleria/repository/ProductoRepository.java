package com.papeleria.repository;

import com.papeleria.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    // Todos los activos
    List<Producto> findByActivoTrue();

    // Productos con stock bajo o igual al mínimo
    @Query("SELECT p FROM Producto p WHERE p.stock <= p.stockMinimo AND p.activo = true")
    List<Producto> findProductosConStockBajo();

    // Contar total de productos activos
    long countByActivoTrue();

    // Busqueda para Punto de Venta: solo productos activos con stock disponible
    List<Producto> findByActivoTrueAndStockGreaterThanAndNombreContainingIgnoreCase(Integer stock, String nombre);
}
