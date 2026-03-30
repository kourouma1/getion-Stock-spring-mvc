package com.example.geststock.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller gérant l'affichage de la page de connexion.
 *
 * <p>Ce controller est nécessaire car Spring Security gère le processus
 * d'authentification (POST /login), mais pas l'affichage initial de la
 * page HTML si on utilise un template personnalisé (GET /login).</p>
 *
 * @author GestStock Team
 * @version 1.0
 */
@Controller
public class LoginController {

    /**
     * Affiche la page de connexion personnalisée.
     *
     * <p>Le template correspondant est {@code src/main/resources/templates/login.html}.</p>
     *
     * @return le nom du template HTML à afficher
     */
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /**
     * Redirection par défaut de la racine vers le tableau de bord.
     *
     * <p>Si l'utilisateur est déjà connecté et accède à {@code /},
     * il est automatiquement redirigé vers son dashboard.</p>
     *
     * @return une redirection vers /dashboard
     */
    @GetMapping("/")
    public String redirectRoot() {
        return "redirect:/dashboard";
    }
}
