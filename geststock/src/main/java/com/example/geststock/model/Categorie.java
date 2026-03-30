package com.example.geststock.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Entité JPA représentant une catégorie de produits dans le système de gestion de stock.
 *
 * <p>Une catégorie permet de regrouper les produits par famille logique,
 * par exemple : "Électronique", "Alimentaire", "Fournitures de bureau".</p>
 *
 * <p>Annotations Lombok utilisées :</p>
 * <ul>
 *   <li>{@code @Data}         : génère getters, setters, equals, hashCode, toString</li>
 *   <li>{@code @NoArgsConstructor} : génère un constructeur sans argument (requis par JPA)</li>
 *   <li>{@code @AllArgsConstructor}: génère un constructeur avec tous les arguments</li>
 * </ul>
 *
 * @author GestStock Team
 * @version 1.0
 */
@Entity
@Table(name = "categories") // Nom de la table en base de données
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Categorie {

    /**
     * Identifiant unique de la catégorie.
     * Généré automatiquement par la base de données (SERIAL / BIGSERIAL en PostgreSQL).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nom de la catégorie. Doit être unique et non vide.
     * Contrainte de longueur : entre 2 et 100 caractères.
     */
    @NotBlank(message = "Le nom de la catégorie est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caractères")
    @Column(nullable = false, unique = true, length = 100)
    private String nom;

    /**
     * Description optionnelle de la catégorie.
     * Permet de donner plus de contexte sur le type de produits regroupés.
     */
    @Size(max = 500, message = "La description ne peut pas dépasser 500 caractères")
    @Column(length = 500)
    private String description;

    /**
     * Liste des produits appartenant à cette catégorie.
     *
     * <p>Relation bidirectionnelle One-To-Many :</p>
     * <ul>
     *   <li>{@code mappedBy = "categorie"} : la relation est gérée du côté du Produit</li>
     *   <li>{@code FetchType.LAZY}         : les produits ne sont chargés que si nécessaire (performance)</li>
     *   <li>{@code cascade = ...REMOVE}    : si la catégorie est supprimée, les produits le sont aussi</li>
     * </ul>
     */
    @OneToMany(mappedBy = "categorie", fetch = FetchType.LAZY)
    private List<Produit> produits;
}
