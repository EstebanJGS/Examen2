package com.upiiz.examen2.services;

import com.upiiz.examen2.entities.DetalleVenta;
import com.upiiz.examen2.entities.Producto;
import com.upiiz.examen2.entities.Venta;
import com.upiiz.examen2.repositories.DetalleVentaRepository;
import com.upiiz.examen2.repositories.ProductoRepository;
import com.upiiz.examen2.repositories.VentaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class DetalleVentaService {

    @Autowired
    private DetalleVentaRepository detalleVentaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private VentaRepository ventaRepository;

    public List<DetalleVenta> listarPorVenta(Long ventaId) {
        return detalleVentaRepository.findByVentaId(ventaId);
    }

    public DetalleVenta agregarDetalle(Long ventaId, Long productoId, Integer cantidad) {
        Producto producto = productoRepository.findById(productoId)
            .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        BigDecimal precioUnitario = producto.getPrecio();
        BigDecimal subtotal = precioUnitario.multiply(BigDecimal.valueOf(cantidad));

        DetalleVenta detalle = new DetalleVenta();
        detalle.setVentaId(ventaId);
        detalle.setProductoId(productoId);
        detalle.setCantidad(cantidad);
        detalle.setPrecioUnitario(precioUnitario);
        detalle.setSubtotal(subtotal);
        detalleVentaRepository.save(detalle);

        Venta venta = ventaRepository.findById(ventaId)
            .orElseThrow(() -> new RuntimeException("Venta no encontrada"));
        BigDecimal nuevoTotal = (venta.getTotal() != null ? venta.getTotal() : BigDecimal.ZERO).add(subtotal);
        venta.setTotal(nuevoTotal);
        ventaRepository.save(venta);

        return detalle;
    }

    public void eliminar(Long id) {
        detalleVentaRepository.deleteById(id);
    }

    public long contarTodos() {
        return detalleVentaRepository.count();
    }
}
