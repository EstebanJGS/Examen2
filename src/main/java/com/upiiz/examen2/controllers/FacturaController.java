package com.upiiz.examen2.controllers;

import com.upiiz.examen2.entities.DetalleVenta;
import com.upiiz.examen2.entities.Producto;
import com.upiiz.examen2.entities.Venta;
import com.upiiz.examen2.services.DetalleVentaService;
import com.upiiz.examen2.services.ProductoService;
import com.upiiz.examen2.services.VentaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequestMapping("/facturas")
public class FacturaController {

    @Autowired private VentaService ventaService;
    @Autowired private DetalleVentaService detalleVentaService;
    @Autowired private ProductoService productoService;

    private boolean sinSesion(HttpSession session) {
        return session.getAttribute("usuarioLogueado") == null;
    }

    @GetMapping
    public String listado(@RequestParam(defaultValue = "0") int page, Model model, HttpSession session) {
        if (sinSesion(session)) return "redirect:/login";
        Page<Venta> pageResult = ventaService.listarPaginado(PageRequest.of(page, 10));
        model.addAttribute("ventas", pageResult.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", pageResult.getTotalPages());
        return "pasteleria/vista/listado_facturas";
    }

    @GetMapping("/generar/{id}")
    public String generarFactura(@PathVariable Long id, Model model, HttpSession session) {
        if (sinSesion(session)) return "redirect:/login";
        Optional<Venta> ventaOpt = ventaService.buscarPorId(id);
        if (ventaOpt.isEmpty()) return "redirect:/facturas";

        Venta venta = ventaOpt.get();
        List<DetalleVenta> detalles = detalleVentaService.listarPorVenta(id);

        List<Map<String, Object>> items = new ArrayList<>();
        for (DetalleVenta d : detalles) {
            Map<String, Object> item = new LinkedHashMap<>();
            Optional<Producto> productoOpt = productoService.buscarPorId(d.getProductoId());
            item.put("nombre", productoOpt.map(Producto::getNombre).orElse("N/A"));
            item.put("cantidad", d.getCantidad());
            item.put("precioUnitario", d.getPrecioUnitario());
            item.put("subtotal", d.getSubtotal());
            items.add(item);
        }

        model.addAttribute("venta", venta);
        model.addAttribute("items", items);
        model.addAttribute("numeroFactura", String.format("FAC-%04d", venta.getVentaId()));
        return "pasteleria/vista/invoice";
    }
}
