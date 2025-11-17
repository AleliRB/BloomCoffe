package com.example.demo.controllers;

import org.springframework.ui.Model;
import com.example.demo.dtos.LoginDTO;
import com.example.demo.dtos.RegistroDTO;
import com.example.demo.entities.Cliente;
import com.example.demo.services.ClienteService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private ClienteService clienteService;

    /**
     * Mostrar formulario de LOGIN
     */
    @GetMapping("/login")
    public String mostrarLogin(Model model) {
        model.addAttribute("loginDTO", new LoginDTO());
        return "auth/login";
    }

    /**
     * Procesar LOGIN
     */
    @PostMapping("/login")
    public String procesarLogin(@Valid @ModelAttribute LoginDTO loginDTO,
                                BindingResult result,
                                HttpSession session,
                                RedirectAttributes flash,
                                Model model) {

        if (result.hasErrors()) {
            return "auth/login";
        }

        try {
            // ========== VALIDACIÓN ESPECIAL PARA ADMIN ==========
            if ("admin@gmail.com".equals(loginDTO.getEmail()) &&
                    "admin123".equals(loginDTO.getPassword())) {

                // Login como ADMIN
                session.setAttribute("clienteId", -1); // ID especial para admin
                session.setAttribute("clienteNombre", "Administrador");
                session.setAttribute("clienteEmail", "admin@gmail.com");
                session.setAttribute("isAdmin", true); // Marcar como admin

                flash.addFlashAttribute("success", "¡Bienvenido Administrador!");
                return "redirect:/admin/productos"; // Redirigir a panel admin
            }

            // ========== LOGIN NORMAL DE CLIENTES ==========
            Cliente cliente = clienteService.login(loginDTO.getEmail(), loginDTO.getPassword());

            // Guardar cliente en sesión
            session.setAttribute("clienteId", cliente.getIdCliente());
            session.setAttribute("clienteNombre", cliente.getNombres());
            session.setAttribute("clienteEmail", cliente.getEmail());
            session.setAttribute("isAdmin", false); // NO es admin

            flash.addFlashAttribute("success", "¡Bienvenido " + cliente.getNombres() + "!");
            return "redirect:/productos";

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "auth/login";
        }
    }

    /**
     * Mostrar formulario de REGISTRO
     */
    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {
        model.addAttribute("registroDTO", new RegistroDTO());
        return "auth/registro";
    }

    /**
     * Procesar REGISTRO
     */
    @PostMapping("/registro")
    public String procesarRegistro(@Valid @ModelAttribute RegistroDTO registroDTO,
                                   BindingResult result,
                                   RedirectAttributes flash,
                                   Model model) {

        if (result.hasErrors()) {
            return "auth/registro";
        }

        try {
            clienteService.registrarCliente(registroDTO);
            flash.addFlashAttribute("success", "¡Registro exitoso! Ahora puedes iniciar sesión");
            return "redirect:/auth/login";

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "auth/registro";
        }
    }

    /**
     * LOGOUT - Cerrar sesión
     */
    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes flash) {
        session.invalidate();
        flash.addFlashAttribute("success", "Sesión cerrada correctamente");
        return "redirect:/auth/login";
    }
}