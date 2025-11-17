package com.example.demo.Controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import com.example.demo.dtos.LoginDTO;
import org.springframework.ui.Model;
@Controller
public class ControllerGlobal {

/*@GetMapping("/")
public String raiz() { 
    return "redirect:/auth/login";
}*/

@GetMapping("/")
public String home() {
    return "index";
}

@GetMapping("/login")
public String login(Model model) {
    model.addAttribute("loginDTO", new LoginDTO());
    return "auth/login";
}

@GetMapping("/nosotros")
public String nosotros() {
    return "nosotros";
}

@GetMapping("/contacto")
public String contacto() {
    return "contacto";
}

}
