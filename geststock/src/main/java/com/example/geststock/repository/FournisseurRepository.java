package com.example.geststock.repository;

import com.example.geststock.model.Fournisseur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository JPA pour l'entité {@link Fournisseur}.
 *
 * <p>Fournit les opérations CRUD de base via {@link JpaRepository},
 * ainsi que des requêtes de recherche dérivées du nom de méthode.</p>
 *
 * @author GestStock Team
 * @version 1.0
 */
@Repository
public interface FournisseurRepository extends JpaRepository<Fournisseur, Long> {

    /**
     * Recherche un fournisseur par son adresse e-mail exacte.
     *
     * @param email l'email exact du fournisseur
     * @return un Optional contenant le fournisseur si trouvé
     */
    Optional<Fournisseur> findByEmail(String email);

    /**
     * Recherche tous les fournisseurs dont le nom contient le mot-clé (insensible à la casse).
     *
     * @param motCle le mot-clé à rechercher dans le nom
     * @return liste des fournisseurs correspondants
     */
    List<Fournisseur> findByNomContainingIgnoreCase(String motCle);

    /**
     * Vérifie si un fournisseur avec cet email existe déjà (validation d'unicité).
     *
     * @param email l'email à vérifier
     * @return {@code true} si un fournisseur possède déjà cet email
     */
    boolean existsByEmail(String email);

    /**
     * Vérifie si un autre fournisseur (différent de l'id donné) possède déjà cet email.
     * Utile lors de la modification pour autoriser la mise à jour d'autres champs.
     *
     * @param email l'email à vérifier
     * @param id    l'identifiant du fournisseur à exclure de la vérification
     * @return {@code true} si un autre fournisseur a cet email
     */
    boolean existsByEmailAndIdNot(String email, Long id);
}
