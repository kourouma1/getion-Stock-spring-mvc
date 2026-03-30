package com.example.geststock.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Entité JPA représentant un fournisseur dans le système de gestion de stock.
 *
 * <p>Un fournisseur est l'entreprise ou la personne qui approvisionne les produits.
 * Chaque produit peut être associé à un fournisseur principal.</p>
 *
 * @author GestStock Team
 * @version 1.0
 */
@Entity
@Table(name = "fournisseurs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Fournisseur {

    /**
     * Identifiant unique du fournisseur, généré automatiquement par PostgreSQL.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Raison sociale ou nom commercial du fournisseur.
     * Ce champ est obligatoire et doit être unique.
     */
    @NotBlank(message = "Le nom du fournisseur est obligatoire")
    @Size(min = 2, max = 150, message = "Le nom doit contenir entre 2 et 150 caractères")
    @Column(nullable = false, unique = true, length = 150)
    private String nom;

    /**
     * Adresse e-mail du fournisseur pour les commandes et la communication.
     * Doit respecter le format standard d'une adresse email.
     */
    @Email(message = "L'adresse email n'est pas valide")
    @Size(max = 200)
    @Column(unique = true, length = 200)
    private String email;

    /**
     * Numéro de téléphone du fournisseur (format libre pour accommoder les numéros internationaux).
     */
    @Size(max = 20, message = "Le téléphone ne peut pas dépasser 20 caractères")
    @Column(length = 20)
    private String telephone;

    /**
     * Adresse postale complète du fournisseur.
     */
    @Size(max = 500)
    @Column(length = 500)
    private String adresse;

    /**
     * Liste des produits fournis par ce fournisseur.
     * Relation One-To-Many avec chargement différé (LAZY) pour des raisons de performance.
     */
    @OneToMany(mappedBy = "fournisseur", fetch = FetchType.LAZY)
    private List<Produit> produits;
}
