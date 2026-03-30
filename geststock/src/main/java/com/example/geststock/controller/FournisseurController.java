package com.example.geststock.controller;

import com.example.geststock.model.Fournisseur;
import com.example.geststock.service.FournisseurService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller Spring MVC pour la gestion CRUD des fournisseurs.
 *
 * <p>Applique le pattern PRG (Post-Redirect-Get) pour toutes les soumissions de formulaire,
 * ce qui évite la re-soumission accidentelle lors d'un rechargement de page.</p>
 *
 * @author GestStock Team
 * @version 1.0
 */
@Controller
@RequestMapping("/fournisseurs")
@RequiredArgsConstructor
public class FournisseurController {

    private final FournisseurService fournisseurService;

    /**
     * Affiche la liste de tous les fournisseurs avec recherche optionnelle.
     *
     * @param motCle le terme de recherche (paramètre URL facultatif)
     * @param model  le modèle Thymeleaf
     * @return le template "fournisseurs/liste"
     */
    @GetMapping
    public String lister(@RequestParam(required = false) String motCle, Model model) {
        model.addAttribute("fournisseurs", fournisseurService.rechercher(motCle));
        model.addAttribute("motCle", motCle);
        return "fournisseurs/liste";
    }

    /**
     * Affiche le formulaire vide pour créer un nouveau fournisseur.
     *
     * @param model le modèle Thymeleaf
     * @return le template "fournisseurs/formulaire"
     */
    @GetMapping("/nouveau")
    public String afficherFormulaireCreation(Model model) {
        model.addAttribute("fournisseur", new Fournisseur());
        model.addAttribute("titre", "Nouveau Fournisseur");
        return "fournisseurs/formulaire";
    }

    /**
     * Traite la soumission du formulaire de création ou modification d'un fournisseur.
     *
     * @param fournisseur      l'objet lié depuis le formulaire HTML
     * @param bindingResult    les erreurs de validation Bean Validation
     * @param redirectAttributes messages flash pour après la redirection
     * @param model            le modèle Thymeleaf
     * @return redirection vers la liste si succès, formulaire si erreurs
     */
    @PostMapping("/sauvegarder")
    public String sauvegarder(@Valid @ModelAttribute Fournisseur fournisseur,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("titre", fournisseur.getId() == null ? "Nouveau Fournisseur" : "Modifier Fournisseur");
            return "fournisseurs/formulaire";
        }

        try {
            fournisseurService.sauvegarder(fournisseur);
            redirectAttributes.addFlashAttribute("succesMessage",
                "Fournisseur '" + fournisseur.getNom() + "' sauvegardé avec succès !");
        } catch (IllegalArgumentException e) {
            model.addAttribute("erreurMessage", e.getMessage());
            model.addAttribute("titre", fournisseur.getId() == null ? "Nouveau Fournisseur" : "Modifier Fournisseur");
            return "fournisseurs/formulaire";
        }

        return "redirect:/fournisseurs";
    }

    /**
     * Affiche le formulaire pré-rempli pour modifier un fournisseur.
     *
     * @param id                 l'identifiant du fournisseur à modifier
     * @param model              le modèle Thymeleaf
     * @param redirectAttributes attributs flash en cas de fournisseur introuvable
     * @return le template formulaire ou redirection vers la liste
     */
    @GetMapping("/modifier/{id}")
    public String afficherFormulaireModification(@PathVariable Long id,
                                                  Model model,
                                                  RedirectAttributes redirectAttributes) {
        return fournisseurService.findById(id)
            .map(f -> {
                model.addAttribute("fournisseur", f);
                model.addAttribute("titre", "Modifier Fournisseur");
                return "fournisseurs/formulaire";
            })
            .orElseGet(() -> {
                redirectAttributes.addFlashAttribute("erreurMessage", "Fournisseur introuvable (ID: " + id + ")");
                return "redirect:/fournisseurs";
            });
    }

    /**
     * Supprime un fournisseur par son identifiant.
     *
     * @param id                 l'identifiant du fournisseur à supprimer
     * @param redirectAttributes attributs flash pour le message de résultat
     * @return redirection vers la liste des fournisseurs
     */
    @GetMapping("/supprimer/{id}")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            fournisseurService.supprimer(id);
            redirectAttributes.addFlashAttribute("succesMessage", "Fournisseur supprimé avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erreurMessage",
                "Impossible de supprimer ce fournisseur. Il est peut-être lié à des produits.");
        }
        return "redirect:/fournisseurs";
    }
}
