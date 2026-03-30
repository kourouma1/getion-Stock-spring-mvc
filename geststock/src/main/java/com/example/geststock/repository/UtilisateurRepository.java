package com.example.geststock.repository;

import com.example.geststock.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository JPA pour l'entité {@link Utilisateur}.
 *
 * <p>Ce repository est principalement utilisé par {@code UtilisateurDetailsService}
 * pour charger les utilisateurs lors de l'authentification Spring Security.</p>
 *
 * <p><b>Flux d'authentification Spring Security :</b></p>
 * <ol>
 *   <li>L'utilisateur soumet ses identifiants sur le formulaire de login</li>
 *   <li>Spring Security appelle {@code UtilisateurDetailsService.loadUserByUsername(username)}</li>
 *   <li>Ce service utilise {@link #findByUsername(String)} pour chercher l'utilisateur en BDD</li>
 *   <li>Spring Security compare le mot de passe soumis avec le hash BCrypt stocké</li>
 *   <li>Si OK, l'utilisateur est authentifié et la session est créée</li>
 * </ol>
 *
 * @author GestStock Team
 * @version 1.0
 */
@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    /**
     * Recherche un utilisateur par son nom d'utilisateur (login).
     *
     * <p>C'est la méthode centrale utilisée par Spring Security pour l'authentification.
     * Si aucun utilisateur n'est trouvé, Spring Security lève une
     * {@code UsernameNotFoundException}.</p>
     *
     * @param username le nom d'utilisateur à rechercher
     * @return un Optional contenant l'utilisateur si trouvé, vide sinon
     */
    Optional<Utilisateur> findByUsername(String username);

    /**
     * Vérifie si un utilisateur avec ce nom d'utilisateur existe déjà.
     * Utilisé pour valider l'unicité lors de la création d'un compte.
     *
     * @param username le nom d'utilisateur à vérifier
     * @return {@code true} si le username est déjà pris
     */
    boolean existsByUsername(String username);
}
