package com.example.geststock.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entité JPA représentant un utilisateur de l'application.
 *
 * <p>Cette entité est utilisée par Spring Security pour l'authentification.
 * Le mot de passe est stocké sous forme encodée (BCrypt) en base de données,
 * jamais en clair.</p>
 *
 * <p><b>Rôles disponibles :</b></p>
 * <ul>
 *   <li>{@code ROLE_ADMIN}   : accès complet (CRUD sur tout)</li>
 *   <li>{@code ROLE_GESTIONNAIRE} : gestion des produits et mouvements</li>
 *   <li>{@code ROLE_LECTEUR} : lecture seule (consultation uniquement)</li>
 * </ul>
 *
 * @author GestStock Team
 * @version 1.0
 */
@Entity
@Table(name = "utilisateurs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Utilisateur {

    /**
     * Identifiant unique de l'utilisateur, généré automatiquement par PostgreSQL.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nom d'utilisateur unique utilisé pour la connexion.
     * C'est l'identifiant de connexion (login).
     */
    @NotBlank(message = "Le nom d'utilisateur est obligatoire")
    @Size(min = 3, max = 50, message = "Le nom d'utilisateur doit contenir entre 3 et 50 caractères")
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /**
     * Mot de passe encodé en BCrypt.
     *
     * <p><b>Important :</b> Ce champ contient TOUJOURS le hash BCrypt,
     * jamais le mot de passe en clair. Le hachage est effectué dans le service.</p>
     */
    @NotBlank(message = "Le mot de passe est obligatoire")
    @Column(nullable = false)
    private String password;

    /**
     * Prénom et nom complet de l'utilisateur, pour l'affichage dans l'interface.
     */
    @Size(max = 150)
    @Column(length = 150)
    private String nomComplet;

    /**
     * Rôle de l'utilisateur dans l'application.
     *
     * <p>Le préfixe {@code ROLE_} est obligatoire pour Spring Security.
     * Exemples : {@code ROLE_ADMIN}, {@code ROLE_GESTIONNAIRE}, {@code ROLE_LECTEUR}.</p>
     */
    @NotBlank(message = "Le rôle est obligatoire")
    @Column(nullable = false, length = 30)
    private String role = "ROLE_GESTIONNAIRE";

    /**
     * Indique si le compte utilisateur est actif.
     * Un compte désactivé ne peut plus se connecter même si le mot de passe est correct.
     */
    @Column(nullable = false)
    private boolean actif = true;
}
