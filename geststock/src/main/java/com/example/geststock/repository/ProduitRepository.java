package com.example.geststock.repository;

import com.example.geststock.model.Produit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository JPA pour l'entité {@link Produit}.
 *
 * <p>Contient des méthodes de recherche dérivées et des requêtes JPQL personnalisées
 * pour les besoins métier de la gestion de stock.</p>
 *
 * <p><b>Différence entre requête dérivée et {@code @Query} :</b></p>
 * <ul>
 *   <li>Requête dérivée : Spring génère le SQL automatiquement à partir du nom de méthode</li>
 *   <li>{@code @Query} : on écrit soi-même la requête JPQL (Java Persistence Query Language)</li>
 * </ul>
 *
 * @author GestStock Team
 * @version 1.0
 */
@Repository
public interface ProduitRepository extends JpaRepository<Produit, Long> {

    /**
     * Recherche un produit par sa référence unique.
     *
     * @param reference la référence du produit (ex: "REF-001")
     * @return un Optional contenant le produit si trouvé
     */
    Optional<Produit> findByReference(String reference);

    /**
     * Recherche des produits dont le nom ou la référence contient le mot-clé,
     * sans tenir compte de la casse.
     *
     * <p>Requête JPQL utilisée :</p>
     * <pre>
     * SELECT p FROM Produit p
     * WHERE LOWER(p.nom) LIKE LOWER('%motCle%')
     *    OR LOWER(p.reference) LIKE LOWER('%motCle%')
     * </pre>
     *
     * @param motCle le mot-clé à rechercher
     * @return liste des produits correspondants
     */
    @Query("SELECT p FROM Produit p WHERE LOWER(p.nom) LIKE LOWER(CONCAT('%', :motCle, '%')) " +
           "OR LOWER(p.reference) LIKE LOWER(CONCAT('%', :motCle, '%'))")
    List<Produit> rechercherParNomOuReference(String motCle);

    /**
     * Récupère tous les produits dont la quantité en stock est inférieure ou égale
     * au seuil d'alerte défini.
     *
     * <p>Ces produits doivent être mis en évidence sur le tableau de bord
     * pour déclencher un réapprovisionnement urgent.</p>
     *
     * <p>Requête JPQL : {@code SELECT p FROM Produit p WHERE p.quantiteStock <= p.seuilAlerte}</p>
     *
     * @return liste des produits en alerte de stock faible
     */
    @Query("SELECT p FROM Produit p WHERE p.quantiteStock <= p.seuilAlerte ORDER BY p.quantiteStock ASC")
    List<Produit> findProduitsEnAlerteStock();

    /**
     * Compte le nombre de produits dont le stock est en dessous du seuil d'alerte.
     * Utilisé pour afficher le badge d'alerte sur le tableau de bord.
     *
     * @return le nombre de produits en alerte
     */
    @Query("SELECT COUNT(p) FROM Produit p WHERE p.quantiteStock <= p.seuilAlerte")
    long countProduitsEnAlerteStock();

    /**
     * Récupère tous les produits appartenant à une catégorie donnée.
     *
     * @param categorieId l'identifiant de la catégorie
     * @return liste des produits de cette catégorie
     */
    List<Produit> findByCategorieId(Long categorieId);

    /**
     * Récupère tous les produits d'un fournisseur donné.
     *
     * @param fournisseurId l'identifiant du fournisseur
     * @return liste des produits de ce fournisseur
     */
    List<Produit> findByFournisseurId(Long fournisseurId);

    /**
     * Vérifie si une référence produit est déjà utilisée (pour éviter les doublons).
     *
     * @param reference la référence à vérifier
     * @return {@code true} si la référence est déjà attribuée à un produit
     */
    boolean existsByReference(String reference);

    /**
     * Vérifie si un autre produit (différent de l'id donné) utilise déjà cette référence.
     *
     * @param reference la référence à vérifier
     * @param id        l'identifiant du produit à exclure
     * @return {@code true} si un autre produit utilise cette référence
     */
    boolean existsByReferenceAndIdNot(String reference, Long id);
}
