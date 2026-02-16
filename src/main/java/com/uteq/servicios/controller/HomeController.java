package com.uteq.servicios.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model; // Importar Model
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;

@Controller
public class HomeController {

    @GetMapping("/")
    @ResponseBody
    public Map<String, String> home() {
        return Map.of("mensaje", "Aplicación funcionando correctamente");
    }

    @GetMapping("/me")
    public String me(@AuthenticationPrincipal OAuth2User user, Model model) {
        model.addAttribute("userName", user.getAttribute("name"));
        model.addAttribute("userEmail", user.getAttribute("email"));

        String pictureUrl = null;
        Object pictureAttribute = user.getAttribute("picture");

        if (pictureAttribute instanceof String) {
            // Caso de Google: la URL viene directamente.
            pictureUrl = (String) pictureAttribute;
        } else if (pictureAttribute instanceof Map) {
            // Caso de Facebook: la URL está en un objeto anidado.
            Map<String, Object> pictureMap = (Map<String, Object>) pictureAttribute;
            if (pictureMap.containsKey("data")) {
                Map<String, Object> dataMap = (Map<String, Object>) pictureMap.get("data");
                if (dataMap.containsKey("url")) {
                    pictureUrl = (String) dataMap.get("url");
                }
            }
        }

        model.addAttribute("userPicture", pictureUrl);
        model.addAttribute("userAttributes", user.getAttributes()); // Para mostrar todos los atributos
        return "me";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
