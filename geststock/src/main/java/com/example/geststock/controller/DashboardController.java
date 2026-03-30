package com.example.geststock.controller;

import com.example.geststock.service.MouvementStockService;
import com.example.geststock.service.ProduitService;
import com.example.geststock.service.CategorieService;
import com.example.geststock.service.FournisseurService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller du tableau de bord principal de l'application GestStock.
 *
 * <p>Le tableau de bord est la première page que voit l'utilisateur après connexion.
 * Il affiche un résumé de l'état du stock : statistiques globales, alertes,
 * et les derniers mouvements enregistrés.</p>
 *
 * <p><b>Rôle d'un Controller Spring MVC :</b></p>
 * <ul>
 *   <li>Reçoit les requêtes HTTP de l'utilisateur</li>
 *   <li>Appelle les services pour obtenir les données</li>
 *   <li>Ajoute les données au modèle ({@link Model})</li>
 *   <li>Retourne le nom du template Thymeleaf à afficher</li>
 * </ul>
 *
 * @author GestStock Team
 * @version 1.0
 */
@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final ProduitService produitService;
    private final CategorieService categorieService;
    private final FournisseurService fournisseurService;
    private final MouvementStockService mouvementStockService;

    /**
     * Affiche le tableau de bord principal avec les KPIs de stock.
     *
     * <p>Cette méthode est mappée sur la racine ({@code /}) et sur {@code /dashboard}.
     * Elle collecte les indicateurs clés de performance (KPI) et les injecte
     * dans le modèle Thymeleaf.</p>
     *
     * <p><b>Données passées au template :</b></p>
     * <ul>
     *   <li>{@code totalProduits}    : nombre total de produits dans le catalogue</li>
     *   <li>{@code totalCategories}  : nombre total de catégories</li>
     *   <li>{@code totalFournisseurs}: nombre total de fournisseurs</li>
     *   <li>{@code totalMouvements}  : nombre total de mouvements enregistrés</li>
     *   <li>{@code nombreAlertes}    : nombre de produits en dessous du seuil d'alerte</li>
     *   <li>{@code produitsAlerte}   : liste des produits en alerte (pour afficher le détail)</li>
     *   <li>{@code derniersMouvements}: les 10 derniers mouvements de stock</li>
     * </ul>
     *
     * @param model le modèle Thymeleaf (conteneur de données partagé avec la vue HTML)
     * @return le nom du template à afficher ({@code "dashboard"} → {@code templates/dashboard.html})
     */
    @GetMapping({"/", "/dashboard"})
    public String afficherDashboard(Model model) {
        // Statistiques globales pour les cartes KPI
        model.addAttribute("totalProduits", produitService.compter());
        model.addAttribute("totalCategories", categorieService.compter());
        model.addAttribute("totalFournisseurs", fournisseurService.compter());
        model.addAttribute("totalMouvements", mouvementStockService.compter());

        // Alertes de stock faible
        model.addAttribute("nombreAlertes", produitService.compterAlertes());
        model.addAttribute("produitsAlerte", produitService.findProduitsEnAlerteStock());

        // Fil d'activité : 10 derniers mouvements
        model.addAttribute("derniersMouvements", mouvementStockService.findDerniersMovements(10));

        // Retourne le nom du template Thymeleaf à utiliser
        return "dashboard";
    }
}
