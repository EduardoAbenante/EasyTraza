package cat.copernic.backendeasytraza.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class ErrorPageController {

    @GetMapping("/error/403")
    public String error403(HttpServletRequest request, Model model) {
        Object msg = request.getAttribute("errorMessage");
        model.addAttribute("errorMessage", msg != null ? msg : "error.forbidden.access");
        return "error/general";
    }
}
