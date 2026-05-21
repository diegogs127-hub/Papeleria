package com.papeleria.service;

import com.papeleria.model.Movimiento;
import com.papeleria.model.Producto;
import com.papeleria.model.Usuario;
import com.papeleria.model.Venta;
import com.papeleria.model.VentaDetalle;
import com.papeleria.repository.MovimientoRepository;
import com.papeleria.repository.ProductoRepository;
import com.papeleria.repository.UsuarioRepository;
import com.papeleria.repository.VentaRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PosService {

    @Autowired private ProductoRepository productoRepository;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private MovimientoRepository movimientoRepository;
    @Autowired private VentaRepository ventaRepository;

    @Transactional
    public Map<String, Object> confirmarVenta(Map<String, Object> body) throws Exception {
        Integer usuarioId = leerEntero(body.get("usuarioId"), "El usuario es requerido.");
        String metodoPago = String.valueOf(body.getOrDefault("metodoPago", "")).trim().toUpperCase();
        if (!List.of("EFECTIVO", "TARJETA", "TRANSFERENCIA").contains(metodoPago)) {
            throw new Exception("Selecciona un método de pago válido.");
        }

        List<?> productosBody = leerProductos(body.get("productos"));
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new Exception("Usuario no encontrado."));

        Venta venta = new Venta();
        venta.setUsuario(usuario);
        venta.setMetodoPago(metodoPago);
        venta.setFecha(LocalDateTime.now());

        BigDecimal total = BigDecimal.ZERO;
        List<Movimiento> movimientos = new ArrayList<>();

        // Toda la venta se calcula desde BD; el frontend no manda precios ni totales confiables.
        for (Object itemObj : productosBody) {
            if (!(itemObj instanceof Map<?, ?> item)) {
                throw new Exception("Producto inválido en el carrito.");
            }

            Integer productoId = leerEntero(item.get("productoId"), "El producto es requerido.");
            Integer cantidad = leerEntero(item.get("cantidad"), "La cantidad es requerida.");
            if (cantidad < 1) throw new Exception("La cantidad debe ser mayor a 0.");

            Producto producto = productoRepository.findById(productoId)
                    .orElseThrow(() -> new Exception("Producto no encontrado."));
            if (!Boolean.TRUE.equals(producto.getActivo())) {
                throw new Exception("Producto no disponible: " + producto.getNombre());
            }
            if (producto.getStock() < cantidad) {
                throw new Exception("No hay stock suficiente para el producto: " + producto.getNombre());
            }

            BigDecimal precioUnitario = producto.getPrecio();
            BigDecimal subtotal = precioUnitario.multiply(BigDecimal.valueOf(cantidad));
            total = total.add(subtotal);

            producto.setStock(producto.getStock() - cantidad);
            productoRepository.save(producto);

            VentaDetalle detalle = new VentaDetalle();
            detalle.setProducto(producto);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(precioUnitario);
            detalle.setSubtotal(subtotal);
            venta.agregarDetalle(detalle);

            Movimiento movimiento = new Movimiento();
            movimiento.setProducto(producto);
            movimiento.setUsuario(usuario);
            movimiento.setTipo("SALIDA");
            movimiento.setCantidad(cantidad);
            movimiento.setNota("Venta POS - " + metodoPago);
            movimiento.setFecha(venta.getFecha());
            movimientos.add(movimiento);
        }

        venta.setTotal(total);
        Venta guardada = ventaRepository.save(venta);
        movimientoRepository.saveAll(movimientos);

        return respuestaVenta(guardada);
    }

    private List<?> leerProductos(Object productos) throws Exception {
        if (!(productos instanceof List<?> lista) || lista.isEmpty()) {
            throw new Exception("El carrito está vacío.");
        }
        return lista;
    }

    private Integer leerEntero(Object valor, String mensaje) throws Exception {
        if (valor == null || valor.toString().isBlank()) throw new Exception(mensaje);
        return Integer.parseInt(valor.toString());
    }

    private Map<String, Object> respuestaVenta(Venta venta) {
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("ventaId", venta.getId());
        respuesta.put("fecha", venta.getFecha().toString());
        respuesta.put("total", venta.getTotal());
        respuesta.put("metodoPago", venta.getMetodoPago());
        respuesta.put("usuario", venta.getUsuario().getNombre());
        respuesta.put("productosVendidos", venta.getDetalles().stream().map(d -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("productoId", d.getProducto().getId());
            item.put("nombre", d.getProducto().getNombre());
            item.put("cantidad", d.getCantidad());
            item.put("precioUnitario", d.getPrecioUnitario());
            item.put("subtotal", d.getSubtotal());
            return item;
        }).toList());
        return respuesta;
    }
}
