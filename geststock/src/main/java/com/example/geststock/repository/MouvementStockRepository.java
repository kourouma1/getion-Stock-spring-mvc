package com.example.geststock.repository;

import com.example.geststock.model.MouvementStock;
import com.example.geststock.model.MouvementStock.TypeMouvement;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository JPA pour l'entité {@link MouvementStock}.
 *
 * <p>Fournit l'accès à l'historique des mouvements de stock avec des capacités
 * de filtrage par produit, par type, par période et par pagination.</p>
 *
 * <p><b>Note sur {@link Pageable} :</b> Certaines méthodes acceptent un paramètre
 * {@link Pageable} qui permet de limiter le nombre de résultats et de naviguer
 * entre les pages (pagination côté base de données, via LIMIT/OFFSET).</p>
 *
 * @author GestStock Team
 * @version 1.0
 */
@Repository
public interface MouvementStockRepository extends JpaRepository<MouvementStock, Long> {

    /**
     * Récupère tous les mouvements d'un produit donné, triés du plus récent au plus ancien.
     *
     * @param produitId l'identifiant du produit
     * @return liste des mouvements triés par date décroissante
     */
    List<MouvementStock> findByProduitIdOrderByDateMouvementDesc(Long produitId);

    /**
     * Récupère les N derniers mouvements toutes catégories confondues.
     * Utilisé pour afficher le fil d'activité récent sur le tableau de bord.
     *
     * <p>Le paramètre {@link Pageable} est utilisé ici pour limiter les résultats,
     * par exemple : {@code PageRequest.of(0, 10)} retourne les 10 premiers éléments.</p>
     *
     * @param pageable paramètre de pagination (page + taille)
     * @return liste des derniers mouvements
     */
    List<MouvementStock> findAllByOrderByDateMouvementDesc(Pageable pageable);

    /**
     * Récupère tous les mouvements d'un type donné (ENTREE ou SORTIE).
     *
     * @param type le type de mouvement à filtrer
     * @return liste des mouvements du type spécifié
     */
    List<MouvementStock> findByTypeOrderByDateMouvementDesc(TypeMouvement type);

    /**
     * Récupère tous les mouvements réalisés dans une période donnée.
     *
     * <p>Requête JPQL avec paramètres nommés ({@code :debut} et {@code :fin})
     * pour éviter les injections SQL et améliorer la lisibilité.</p>
     *
     * @param debut date-heure de début de la période
     * @param fin   date-heure de fin de la période
     * @return liste des mouvements dans la période, triés par date décroissante
     */
    @Query("SELECT m FROM MouvementStock m WHERE m.dateMouvement BETWEEN :debut AND :fin ORDER BY m.dateMouvement DESC")
    List<MouvementStock> findByPeriode(@Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin);

    /**
     * Calcule la somme totale de quantité entrée pour un produit donné.
     * Utilisé pour calculer le stock théorique depuis les mouvements.
     *
     * @param produitId l'identifiant du produit
     * @return somme des quantités en entrée (null si aucun mouvement)
     */
    @Query("SELECT COALESCE(SUM(m.quantite), 0) FROM MouvementStock m WHERE m.produit.id = :produitId AND m.type = 'ENTREE'")
    int sumEntreesByProduitId(@Param("produitId") Long produitId);

    /**
     * Calcule la somme totale de quantité sortie pour un produit donné.
     *
     * @param produitId l'identifiant du produit
     * @return somme des quantités en sortie
     */
    @Query("SELECT COALESCE(SUM(m.quantite), 0) FROM MouvementStock m WHERE m.produit.id = :produitId AND m.type = 'SORTIE'")
    int sumSortiesByProduitId(@Param("produitId") Long produitId);
}
