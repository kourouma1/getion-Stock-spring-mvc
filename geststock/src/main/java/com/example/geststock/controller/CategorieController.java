package com.example.geststock.controller;

import com.example.geststock.model.Categorie;
import com.example.geststock.service.CategorieService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller Spring MVC pour la gestion CRUD des catégories de produits.
 *
 * <p>Fournit les opérations suivantes :</p>
 * <ul>
 *   <li>Lister toutes les catégories (avec recherche)</li>
 *   <li>Afficher le formulaire de création</li>
 *   <li>Traiter la soumission du formulaire de création</li>
 *   <li>Afficher le formulaire de modification</li>
 *   <li>Traiter la soumission du formulaire de modification</li>
 *   <li>Supprimer une catégorie</li>
 * </ul>
 *
 * <p><b>Pattern PRG (Post-Redirect-Get) :</b></p>
 * <p>Après une soumission de formulaire réussie (POST), on redirige vers une URL GET
 * pour éviter la re-soumission du formulaire lors d'un rechargement de page.
 * Les messages flash ({@link RedirectAttributes}) survivent à la redirection.</p>
 *
 * @author GestStock Team
 * @version 1.0
 */
@Controller
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategorieController {

    private final CategorieService categorieService;

    /**
     * Affiche la liste des catégories avec possibilité de filtrer par mot-clé.
     *
     * @param motCle le terme de recherche (paramètre URL optionnel)
     * @param model  le modèle Thymeleaf
     * @return le template "categories/liste"
     */
    @GetMapping
    public String lister(@RequestParam(required = false) String motCle, Model model) {
        model.addAttribute("categories", categorieService.rechercher(motCle));
        model.addAttribute("motCle", motCle);
        return "categories/liste";
    }

    /**
     * Affiche le formulaire de création d'une nouvelle catégorie.
     *
     * <p>Un objet {@link Categorie} vide est passé au modèle pour que Thymeleaf
     * puisse lier les champs du formulaire ({@code th:object="${categorie}"}).</p>
     *
     * @param model le modèle Thymeleaf
     * @return le template "categories/formulaire"
     */
    @GetMapping("/nouveau")
    public String afficherFormulaireCreation(Model model) {
        model.addAttribute("categorie", new Categorie());
        model.addAttribute("titre", "Nouvelle Catégorie");
        return "categories/formulaire";
    }

    /**
     * Traite la soumission du formulaire de création d'une catégorie.
     *
     * <p><b>Validation :</b> L'annotation {@code @Valid} déclenche les validations
     * Bean Validation (annotées sur les champs de l'entité : @NotBlank, @Size, etc.).
     * Si des erreurs sont trouvées, elles sont stockées dans {@link BindingResult}
     * et le formulaire est réaffiché avec les messages d'erreur.</p>
     *
     * @param categorie        l'objet lié depuis le formulaire HTML (avec binding)
     * @param bindingResult    contient les erreurs de validation (champs invalides)
     * @param redirectAttributes attributs flash pour les messages après redirection
     * @param model            le modèle Thymeleaf
     * @return redirection vers la liste si succès, ou réaffichage du formulaire si erreurs
     */
    @PostMapping("/sauvegarder")
    public String sauvegarder(@Valid @ModelAttribute Categorie categorie,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        // En cas d'erreurs de validation, on reste sur le formulaire
        if (bindingResult.hasErrors()) {
            model.addAttribute("titre", categorie.getId() == null ? "Nouvelle Catégorie" : "Modifier Catégorie");
            return "categories/formulaire";
        }

        try {
            categorieService.sauvegarder(categorie);
            // Message flash : survivra à la redirection (stocké en session temporairement)
            redirectAttributes.addFlashAttribute("succesMessage",
                "Catégorie '" + categorie.getNom() + "' sauvegardée avec succès !");
        } catch (IllegalArgumentException e) {
            // Erreur métier (ex: nom en double) → retour au formulaire avec le message
            model.addAttribute("erreurMessage", e.getMessage());
            model.addAttribute("titre", categorie.getId() == null ? "Nouvelle Catégorie" : "Modifier Catégorie");
            return "categories/formulaire";
        }

        // Pattern PRG : redirection vers GET après un POST réussi
        return "redirect:/categories";
    }

    /**
     * Affiche le formulaire de modification d'une catégorie existante.
     *
     * @param id    l'identifiant de la catégorie à modifier
     * @param model le modèle Thymeleaf
     * @return le template "categories/formulaire" pré-rempli, ou redirection si non trouvée
     */
    @GetMapping("/modifier/{id}")
    public String afficherFormulaireModification(@PathVariable Long id,
                                                  Model model,
                                                  RedirectAttributes redirectAttributes) {
        return categorieService.findById(id)
            .map(categorie -> {
                model.addAttribute("categorie", categorie);
                model.addAttribute("titre", "Modifier Catégorie");
                return "categories/formulaire";
            })
            .orElseGet(() -> {
                redirectAttributes.addFlashAttribute("erreurMessage", "Catégorie introuvable (ID: " + id + ")");
                return "redirect:/categories";
            });
    }

    /**
     * Supprime une catégorie par son identifiant.
     *
     * <p>En cas d'erreur (ex: catégorie liée à des produits), l'exception est attrapée
     * et un message d'erreur est affiché sans faire planter l'application.</p>
     *
     * @param id                 l'identifiant de la catégorie à supprimer
     * @param redirectAttributes attributs flash pour afficher le résultat
     * @return redirection vers la liste des catégories
     */
    @GetMapping("/supprimer/{id}")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categorieService.supprimer(id);
            redirectAttributes.addFlashAttribute("succesMessage", "Catégorie supprimée avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erreurMessage",
                "Impossible de supprimer cette catégorie. Elle est peut-être liée à des produits.");
        }
        return "redirect:/categories";
    }
}
