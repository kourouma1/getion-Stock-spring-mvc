package com.example.geststock.service;

import com.example.geststock.model.Produit;
import com.example.geststock.repository.ProduitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service métier pour la gestion des produits et du stock.
 *
 * <p>Ce service est le cœur de l'application. Il gère la création et modification
 * des produits, ainsi que le contrôle de la cohérence des données de stock.</p>
 *
 * <p><b>Règles métier clés :</b></p>
 * <ul>
 *   <li>La référence d'un produit doit être unique dans tout le système</li>
 *   <li>La quantité en stock ne peut pas être négative</li>
 *   <li>Le seuil d'alerte doit être renseigné pour chaque produit</li>
 * </ul>
 *
 * @author GestStock Team
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
public class ProduitService {

    /** Repository d'accès aux données produits, injecté par le constructeur. */
    private final ProduitRepository produitRepository;

    /**
     * Récupère la liste complète de tous les produits.
     *
     * @return liste de tous les produits enregistrés
     */
    @Transactional(readOnly = true)
    public List<Produit> findAll() {
        return produitRepository.findAll();
    }

    /**
     * Recherche un produit par son identifiant.
     *
     * @param id l'identifiant du produit
     * @return un Optional contenant le produit si trouvé
     */
    @Transactional(readOnly = true)
    public Optional<Produit> findById(Long id) {
        return produitRepository.findById(id);
    }

    /**
     * Recherche des produits par mot-clé (dans le nom ou la référence).
     * Si le mot-clé est vide, retourne tous les produits.
     *
     * @param motCle le terme de recherche
     * @return liste des produits correspondants
     */
    @Transactional(readOnly = true)
    public List<Produit> rechercher(String motCle) {
        if (motCle == null || motCle.isBlank()) {
            return produitRepository.findAll();
        }
        return produitRepository.rechercherParNomOuReference(motCle);
    }

    /**
     * Crée ou modifie un produit en base de données.
     *
     * <p><b>Validation de la référence :</b> la référence doit être unique.
     * Si un autre produit a déjà cette référence, une exception est levée.</p>
     *
     * @param produit le produit à sauvegarder
     * @return le produit sauvegardé avec son ID généré
     * @throws IllegalArgumentException si la référence est déjà utilisée
     */
    @Transactional
    public Produit sauvegarder(Produit produit) {
        // Validation de l'unicité de la référence lors de la création
        if (produit.getId() == null && produitRepository.existsByReference(produit.getReference())) {
            throw new IllegalArgumentException("Un produit avec la référence '" + produit.getReference() + "' existe déjà.");
        }
        // Validation de l'unicité lors de la modification
        if (produit.getId() != null && produitRepository.existsByReferenceAndIdNot(produit.getReference(), produit.getId())) {
            throw new IllegalArgumentException("Un autre produit utilise déjà la référence '" + produit.getReference() + "'.");
        }
        return produitRepository.save(produit);
    }

    /**
     * Supprime un produit par son identifiant.
     *
     * <p><b>Note :</b> En raison de la relation {@code cascade = ALL} sur les mouvements,
     * la suppression d'un produit entraîne la suppression de tout son historique de mouvements.</p>
     *
     * @param id l'identifiant du produit à supprimer
     */
    @Transactional
    public void supprimer(Long id) {
        produitRepository.deleteById(id);
    }

    /**
     * Récupère la liste des produits dont le stock est inférieur ou égal au seuil d'alerte.
     * Ces produits nécessitent un réapprovisionnement urgent.
     *
     * @return liste des produits en rupture de stock
     */
    @Transactional(readOnly = true)
    public List<Produit> findProduitsEnAlerteStock() {
        return produitRepository.findProduitsEnAlerteStock();
    }

    /**
     * Compte le nombre de produits en alerte de stock.
     * Utilisé pour afficher le badge d'alerte sur le tableau de bord.
     *
     * @return nombre de produits en alerte
     */
    @Transactional(readOnly = true)
    public long compterAlertes() {
        return produitRepository.countProduitsEnAlerteStock();
    }

    /**
     * Compte le nombre total de produits enregistrés.
     *
     * @return nombre total de produits
     */
    @Transactional(readOnly = true)
    public long compter() {
        return produitRepository.count();
    }

    /**
     * Met à jour la quantité en stock d'un produit directement.
     * Utilisé par {@link MouvementStockService} après un mouvement.
     *
     * @param produit  le produit à mettre à jour
     * @param delta    la variation de stock (+quantité pour ENTREE, -quantité pour SORTIE)
     * @throws IllegalArgumentException si le stock résultant serait négatif
     */
    @Transactional
    public Produit mettreAJourStock(Produit produit, int delta) {
        int nouveauStock = produit.getQuantiteStock() + delta;
        if (nouveauStock < 0) {
            throw new IllegalArgumentException(
                "Stock insuffisant pour '" + produit.getNom() + "'. Stock actuel : "
                + produit.getQuantiteStock() + ", quantité demandée : " + Math.abs(delta)
            );
        }
        produit.setQuantiteStock(nouveauStock);
        return produitRepository.save(produit);
    }
}
