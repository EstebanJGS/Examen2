package com.upiiz.examen2.controllers;

import com.upiiz.examen2.entities.Producto;
import com.upiiz.examen2.entities.Venta;
import com.upiiz.examen2.services.DetalleVentaService;
import com.upiiz.examen2.services.ProductoService;
import com.upiiz.examen2.services.VentaService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/ventas")
public class VentaController {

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
        model.addAttribute("totalVentas", ventaService.contarTodas());
        return "pasteleria/vista/listado_ventas";
    }

    @GetMapping("/nueva")
    public String nueva(Model model, HttpSession session) {
        if (sinSesion(session)) return "redirect:/login";
        model.addAttribute("venta", new Venta());
        return "pasteleria/vista/nueva_venta";
    }

    @PostMapping("/nueva")
    public String guardar(@Valid @ModelAttribute Venta venta,
                          BindingResult result,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        if (sinSesion(session)) return "redirect:/login";
        if (result.hasErrors()) {
            return "pasteleria/vista/nueva_venta";
        }
        venta.setFecha(LocalDateTime.now());
        ventaService.guardar(venta);
        redirectAttributes.addFlashAttribute("success", "Venta creada correctamente.");
        return "redirect:/ventas";
    }

    @GetMapping("/{id}/agregar")
    public String mostrarFormDetalle(@PathVariable Long id, Model model, HttpSession session) {
        if (sinSesion(session)) return "redirect:/login";
        Optional<Venta> venta = ventaService.buscarPorId(id);
        if (venta.isEmpty()) return "redirect:/ventas";
        List<Producto> productos = productoService.listarTodos();
        model.addAttribute("venta", venta.get());
        model.addAttribute("productos", productos);
        return "pasteleria/vista/agregar_detalle";
    }

    @PostMapping("/{id}/agregar")
    public String guardarDetalle(@PathVariable Long id,
                                 @RequestParam Long productoId,
                                 @RequestParam Integer cantidad,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        if (sinSesion(session)) return "redirect:/login";
        try {
            detalleVentaService.agregarDetalle(id, productoId, cantidad);
            redirectAttributes.addFlashAttribute("success", "Producto agregado a la venta.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al agregar producto: " + e.getMessage());
        }
        return "redirect:/ventas";
    }

    @GetMapping("/eliminar/{id}")
    public String confirmarEliminar(@PathVariable Long id, Model model, HttpSession session) {
        if (sinSesion(session)) return "redirect:/login";
        Optional<Venta> venta = ventaService.buscarPorId(id);
        if (venta.isEmpty()) return "redirect:/ventas";
        model.addAttribute("venta", venta.get());
        return "pasteleria/vista/eliminar_venta";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (sinSesion(session)) return "redirect:/login";
        ventaService.eliminar(id);
        redirectAttributes.addFlashAttribute("success", "Venta eliminada correctamente.");
        return "redirect:/ventas";
    }
}
