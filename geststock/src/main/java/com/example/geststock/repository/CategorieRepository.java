package com.example.geststock.repository;

import com.example.geststock.model.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository JPA pour l'entité {@link Categorie}.
 *
 * <p>Étend {@link JpaRepository} qui fournit automatiquement les méthodes CRUD standard :</p>
 * <ul>
 *   <li>{@code save(entity)}     : insérer ou mettre à jour une catégorie</li>
 *   <li>{@code findById(id)}     : trouver une catégorie par son identifiant</li>
 *   <li>{@code findAll()}        : récupérer toutes les catégories</li>
 *   <li>{@code deleteById(id)}   : supprimer une catégorie par son identifiant</li>
 *   <li>{@code count()}          : compter le nombre total de catégories</li>
 * </ul>
 *
 * <p>Les méthodes {@code findBy*} sont générées automatiquement par Spring Data JPA
 * à partir du nom de la méthode (pas besoin d'écrire du SQL).</p>
 *
 * @author GestStock Team
 * @version 1.0
 */
@Repository
public interface CategorieRepository extends JpaRepository<Categorie, Long> {

    /**
     * Recherche une catégorie par son nom exact (sensible à la casse).
     *
     * <p>Spring Data JPA traduit automatiquement ce nom de méthode en :
     * {@code SELECT * FROM categories WHERE nom = ?}</p>
     *
     * @param nom le nom exact de la catégorie à chercher
     * @return un {@link Optional} contenant la catégorie si trouvée, vide sinon
     */
    Optional<Categorie> findByNom(String nom);

    /**
     * Recherche toutes les catégories dont le nom contient la chaîne donnée,
     * sans tenir compte de la casse (insensitive).
     *
     * <p>SQL généré : {@code SELECT * FROM categories WHERE LOWER(nom) LIKE LOWER('%motcle%')}</p>
     *
     * @param motCle le mot-clé à chercher dans le nom de la catégorie
     * @return la liste des catégories correspondantes (peut être vide)
     */
    List<Categorie> findByNomContainingIgnoreCase(String motCle);

    /**
     * Vérifie si une catégorie existe déjà avec ce nom (pour la validation d'unicité).
     *
     * <p>Utilisé avant la création ou la modification d'une catégorie pour éviter les doublons.</p>
     *
     * @param nom le nom à vérifier
     * @return {@code true} si une catégorie avec ce nom existe déjà, {@code false} sinon
     */
    boolean existsByNom(String nom);

    /**
     * Vérifie si une autre catégorie (différente de celle avec l'id donné) possède déjà ce nom.
     * Utilisé lors de la modification pour permettre de changer d'autres champs sans conflict.
     *
     * @param nom le nom à vérifier
     * @param id  l'identifiant de la catégorie actuellement modifiée (à exclure de la vérification)
     * @return {@code true} si une autre catégorie porte ce nom, {@code false} sinon
     */
    boolean existsByNomAndIdNot(String nom, Long id);
}
