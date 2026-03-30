package com.example.geststock.controller;

import com.example.geststock.model.MouvementStock;
import com.example.geststock.model.MouvementStock.TypeMouvement;
import com.example.geststock.service.MouvementStockService;
import com.example.geststock.service.ProduitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller Spring MVC pour la saisie et la consultation des mouvements de stock.
 *
 * <p>Ce controller est le point d'entrée pour toutes les opérations qui modifient
 * le niveau de stock réel des produits :</p>
 * <ul>
 *   <li>Enregistrement d'une entrée en stock (livraison, retour)</li>
 *   <li>Enregistrement d'une sortie de stock (vente, consommation)</li>
 *   <li>Consultation de l'historique des mouvements</li>
 * </ul>
 *
 * <p><b>Traçabilité :</b> Le nom de l'utilisateur connecté est récupéré via le paramètre
 * {@link Authentication} de Spring Security et stocké dans chaque mouvement.</p>
 *
 * @author GestStock Team
 * @version 1.0
 */
@Controller
@RequestMapping("/mouvements")
@RequiredArgsConstructor
public class MouvementStockController {

    private final MouvementStockService mouvementStockService;
    private final ProduitService produitService;

    /**
     * Affiche la liste de tous les mouvements de stock, du plus récent au plus ancien.
     *
     * @param model le modèle Thymeleaf
     * @return le template "mouvements/liste"
     */
    @GetMapping
    public String lister(Model model) {
        model.addAttribute("mouvements", mouvementStockService.findAll());
        return "mouvements/liste";
    }

    /**
     * Affiche le formulaire de saisie d'un nouveau mouvement de stock.
     *
     * <p>La liste de tous les produits est chargée pour peupler le menu déroulant
     * de sélection du produit concerné par le mouvement.</p>
     *
     * <p>Les types de mouvement disponibles ({@link TypeMouvement#ENTREE} et
     * {@link TypeMouvement#SORTIE}) sont aussi passés au modèle.</p>
     *
     * @param model le modèle Thymeleaf
     * @return le template "mouvements/formulaire"
     */
    @GetMapping("/nouveau")
    public String afficherFormulaire(Model model) {
        model.addAttribute("mouvement", new MouvementStock());
        model.addAttribute("produits", produitService.findAll());
        model.addAttribute("typesMouvement", TypeMouvement.values());
        return "mouvements/formulaire";
    }

    /**
     * Traite la soumission du formulaire de mouvement de stock.
     *
     * <p><b>Récupération de l'utilisateur connecté :</b> Spring MVC injecte automatiquement
     * l'objet {@link Authentication} qui représente l'utilisateur actuellement authentifié.
     * {@code authentication.getName()} retourne le username de cet utilisateur.</p>
     *
     * <p><b>En cas de stock insuffisant pour une sortie :</b> une {@link IllegalArgumentException}
     * est levée par le service, attrapée ici et affichée comme message d'erreur.</p>
     *
     * @param mouvement          le mouvement à enregistrer (lié depuis le formulaire HTML)
     * @param bindingResult      les erreurs de validation
     * @param authentication     l'utilisateur Spring Security actuellement connecté
     * @param redirectAttributes attributs flash pour les messages après redirection
     * @param model              le modèle Thymeleaf
     * @return redirection vers la liste si succès, formulaire si erreurs
     */
    @PostMapping("/sauvegarder")
    public String sauvegarder(@Valid @ModelAttribute MouvementStock mouvement,
                               BindingResult bindingResult,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("produits", produitService.findAll());
            model.addAttribute("typesMouvement", TypeMouvement.values());
            return "mouvements/formulaire";
        }

        try {
            // Récupération du nom d'utilisateur connecté pour la traçabilité
            String username = authentication != null ? authentication.getName() : "anonyme";

            // Enregistrement du mouvement et mise à jour automatique du stock
            mouvementStockService.enregistrerMouvement(mouvement, username);

            redirectAttributes.addFlashAttribute("succesMessage",
                "Mouvement de stock enregistré avec succès !");
        } catch (IllegalArgumentException e) {
            // Cas : stock insuffisant pour une sortie
            model.addAttribute("erreurMessage", e.getMessage());
            model.addAttribute("produits", produitService.findAll());
            model.addAttribute("typesMouvement", TypeMouvement.values());
            return "mouvements/formulaire";
        }

        return "redirect:/mouvements";
    }

    /**
     * Affiche l'historique des mouvements pour un produit spécifique.
     *
     * <p>Utile pour voir toutes les entrées et sorties d'un produit particulier
     * et comprendre l'évolution de son stock dans le temps.</p>
     *
     * @param produitId l'identifiant du produit dont on veut voir l'historique
     * @param model     le modèle Thymeleaf
     * @return le template "mouvements/liste" filtré par produit
     */
    @GetMapping("/produit/{produitId}")
    public String listerParProduit(@PathVariable Long produitId, Model model) {
        produitService.findById(produitId).ifPresent(p -> {
            model.addAttribute("produit", p);
            model.addAttribute("mouvements", mouvementStockService.findByProduit(produitId));
        });
        return "mouvements/liste";
    }
}
