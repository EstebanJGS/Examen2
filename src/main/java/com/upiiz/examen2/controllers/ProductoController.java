package com.upiiz.examen2.controllers;

import com.upiiz.examen2.entities.Producto;
import com.upiiz.examen2.services.ProductoService;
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

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/productos")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    private boolean sinSesion(HttpSession session) {
        return session.getAttribute("usuarioLogueado") == null;
    }

    @GetMapping
    public String listado(@RequestParam(defaultValue = "0") int page, Model model, HttpSession session) {
        if (sinSesion(session)) return "redirect:/login";
        Page<Producto> pageResult = productoService.listarPaginado(PageRequest.of(page, 10));
        model.addAttribute("productos", pageResult.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", pageResult.getTotalPages());
        model.addAttribute("totalProductos", productoService.contarTodos());
        model.addAttribute("categorias", productoService.contarPorCategoria());
        return "pasteleria/vista/listado_productos";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model, HttpSession session) {
        if (sinSesion(session)) return "redirect:/login";
        model.addAttribute("producto", new Producto());
        model.addAttribute("categoriasOpciones", List.of("Pasteles", "Cupcakes", "Galletas", "Panes", "Bebidas", "Otros"));
        return "pasteleria/vista/agregar_producto";
    }

    @PostMapping("/nuevo")
    public String guardar(@Valid @ModelAttribute Producto producto,
                          BindingResult result,
                          Model model,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        if (sinSesion(session)) return "redirect:/login";
        if (result.hasErrors()) {
            model.addAttribute("categoriasOpciones", List.of("Pasteles", "Cupcakes", "Galletas", "Panes", "Bebidas", "Otros"));
            return "pasteleria/vista/agregar_producto";
        }
        productoService.guardar(producto);
        redirectAttributes.addFlashAttribute("success", "Producto guardado correctamente.");
        return "redirect:/productos";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, HttpSession session) {
        if (sinSesion(session)) return "redirect:/login";
        Optional<Producto> producto = productoService.buscarPorId(id);
        if (producto.isEmpty()) return "redirect:/productos";
        model.addAttribute("producto", producto.get());
        model.addAttribute("categoriasOpciones", List.of("Pasteles", "Cupcakes", "Galletas", "Panes", "Bebidas", "Otros"));
        return "pasteleria/vista/editar_producto";
    }

    @PostMapping("/editar/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute Producto producto,
                             BindingResult result,
                             Model model,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        if (sinSesion(session)) return "redirect:/login";
        if (result.hasErrors()) {
            model.addAttribute("categoriasOpciones", List.of("Pasteles", "Cupcakes", "Galletas", "Panes", "Bebidas", "Otros"));
            return "pasteleria/vista/editar_producto";
        }
        producto.setProductoId(id);
        productoService.guardar(producto);
        redirectAttributes.addFlashAttribute("success", "Producto actualizado correctamente.");
        return "redirect:/productos";
    }

    @GetMapping("/eliminar/{id}")
    public String confirmarEliminar(@PathVariable Long id, Model model, HttpSession session) {
        if (sinSesion(session)) return "redirect:/login";
        Optional<Producto> producto = productoService.buscarPorId(id);
        if (producto.isEmpty()) return "redirect:/productos";
        model.addAttribute("producto", producto.get());
        return "pasteleria/vista/eliminar_producto";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (sinSesion(session)) return "redirect:/login";
        productoService.eliminar(id);
        redirectAttributes.addFlashAttribute("success", "Producto eliminado correctamente.");
        return "redirect:/productos";
    }
}
