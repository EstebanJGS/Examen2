package com.upiiz.examen2.controllers;

import com.upiiz.examen2.services.ProductoService;
import com.upiiz.examen2.services.VentaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/pasteleria")
public class HomeController {

    @Autowired private ProductoService productoService;
    @Autowired private VentaService ventaService;

    @GetMapping("/index")
    public String index(Model model, HttpSession session) {
        if (session.getAttribute("usuarioLogueado") == null) return "redirect:/login";
        model.addAttribute("totalProductos", productoService.contarTodos());
        model.addAttribute("totalVentas", ventaService.contarTodas());
        model.addAttribute("totalIngresos", ventaService.calcularTotalGeneral());
        model.addAttribute("categorias", productoService.contarPorCategoria());
        model.addAttribute("ventasPorMes", ventaService.contarVentasPorMes());
        return "pasteleria/index";
    }

    @GetMapping("/estadistica")
    public String estadistica(Model model, HttpSession session) {
        if (session.getAttribute("usuarioLogueado") == null) return "redirect:/login";
        model.addAttribute("totalProductos", productoService.contarTodos());
        model.addAttribute("totalVentas", ventaService.contarTodas());
        model.addAttribute("totalIngresos", ventaService.calcularTotalGeneral());
        model.addAttribute("categorias", productoService.contarPorCategoria());
        model.addAttribute("ventasPorMes", ventaService.contarVentasPorMes());
        model.addAttribute("ingresosPorMes", ventaService.ingresosPorMes());
        model.addAttribute("ultimasVentas", ventaService.listarTodas()
            .stream().sorted((a, b) -> b.getFecha().compareTo(a.getFecha()))
            .limit(10).toList());
        return "pasteleria/vista/estadistica";
    }
}
