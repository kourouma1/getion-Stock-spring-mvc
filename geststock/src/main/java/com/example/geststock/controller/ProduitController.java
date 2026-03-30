package com.example.geststock.controller;

import com.example.geststock.model.Produit;
import com.example.geststock.service.CategorieService;
import com.example.geststock.service.FournisseurService;
import com.example.geststock.service.ProduitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller Spring MVC pour la gestion CRUD des produits.
 *
 * <p>En plus du CRUD standard, ce controller charge les catégories et fournisseurs
 * pour peupler les listes déroulantes ({@code <select>}) du formulaire de produit.</p>
 *
 * @author GestStock Team
 * @version 1.0
 */
@Controller
@RequestMapping("/produits")
@RequiredArgsConstructor
public class ProduitController {

    private final ProduitService produitService;
    private final CategorieService categorieService;
    private final FournisseurService fournisseurService;

    /**
     * Affiche la liste de tous les produits avec possibilité de recherche.
     * Les produits en alerte de stock sont mis en évidence dans la vue.
     *
     * @param motCle le terme de recherche (optionnel)
     * @param model  le modèle Thymeleaf
     * @return le template "produits/liste"
     */
    @GetMapping
    public String lister(@RequestParam(required = false) String motCle, Model model) {
        model.addAttribute("produits", produitService.rechercher(motCle));
        model.addAttribute("motCle", motCle);
        model.addAttribute("nombreAlertes", produitService.compterAlertes());
        return "produits/liste";
    }

    /**
     * Affiche le formulaire de création d'un nouveau produit.
     *
     * <p>Les listes de catégories et de fournisseurs sont chargées et passées
     * au modèle pour remplir les menus déroulants du formulaire.</p>
     *
     * @param model le modèle Thymeleaf
     * @return le template "produits/formulaire"
     */
    @GetMapping("/nouveau")
    public String afficherFormulaireCreation(Model model) {
        model.addAttribute("produit", new Produit());
        model.addAttribute("titre", "Nouveau Produit");
        // On passe les listes pour les <select> du formulaire
        model.addAttribute("categories", categorieService.findAll());
        model.addAttribute("fournisseurs", fournisseurService.findAll());
        return "produits/formulaire";
    }

    /**
     * Traite la soumission du formulaire produit (création ou modification).
     *
     * <p>En cas d'erreur de validation ou d'erreur métier, les listes de catégories
     * et fournisseurs sont rechargées pour que le formulaire puisse être réaffiché
     * correctement avec ses listes déroulantes.</p>
     *
     * @param produit          l'objet produit lié depuis le formulaire HTML
     * @param bindingResult    les erreurs de validation Bean Validation
     * @param redirectAttributes attributs flash pour les messages de résultat
     * @param model            le modèle Thymeleaf
     * @return redirection vers la liste si succès, formulaire si erreurs
     */
    @PostMapping("/sauvegarder")
    public String sauvegarder(@Valid @ModelAttribute Produit produit,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        if (bindingResult.hasErrors()) {
            // Recharger les listes déroulantes avant de réafficher le formulaire
            model.addAttribute("categories", categorieService.findAll());
            model.addAttribute("fournisseurs", fournisseurService.findAll());
            model.addAttribute("titre", produit.getId() == null ? "Nouveau Produit" : "Modifier Produit");
            return "produits/formulaire";
        }

        try {
            produitService.sauvegarder(produit);
            redirectAttributes.addFlashAttribute("succesMessage",
                "Produit '" + produit.getNom() + "' sauvegardé avec succès !");
        } catch (IllegalArgumentException e) {
            model.addAttribute("erreurMessage", e.getMessage());
            model.addAttribute("categories", categorieService.findAll());
            model.addAttribute("fournisseurs", fournisseurService.findAll());
            model.addAttribute("titre", produit.getId() == null ? "Nouveau Produit" : "Modifier Produit");
            return "produits/formulaire";
        }

        return "redirect:/produits";
    }

    /**
     * Affiche le formulaire pré-rempli pour modifier un produit existant.
     *
     * @param id                 l'identifiant du produit à modifier
     * @param model              le modèle Thymeleaf
     * @param redirectAttributes attributs flash en cas de produit introuvable
     * @return le template "produits/formulaire" ou redirection
     */
    @GetMapping("/modifier/{id}")
    public String afficherFormulaireModification(@PathVariable Long id,
                                                  Model model,
                                                  RedirectAttributes redirectAttributes) {
        return produitService.findById(id)
            .map(produit -> {
                model.addAttribute("produit", produit);
                model.addAttribute("titre", "Modifier Produit");
                model.addAttribute("categories", categorieService.findAll());
                model.addAttribute("fournisseurs", fournisseurService.findAll());
                return "produits/formulaire";
            })
            .orElseGet(() -> {
                redirectAttributes.addFlashAttribute("erreurMessage", "Produit introuvable (ID: " + id + ")");
                return "redirect:/produits";
            });
    }

    /**
     * Supprime un produit par son identifiant.
     *
     * <p>La suppression d'un produit entraîne également la suppression de tout
     * son historique de mouvements de stock (cascade configurée sur l'entité).</p>
     *
     * @param id                 l'identifiant du produit à supprimer
     * @param redirectAttributes attributs flash pour le message de résultat
     * @return redirection vers la liste des produits
     */
    @GetMapping("/supprimer/{id}")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            produitService.supprimer(id);
            redirectAttributes.addFlashAttribute("succesMessage", "Produit supprimé avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erreurMessage",
                "Impossible de supprimer ce produit : " + e.getMessage());
        }
        return "redirect:/produits";
    }
}
