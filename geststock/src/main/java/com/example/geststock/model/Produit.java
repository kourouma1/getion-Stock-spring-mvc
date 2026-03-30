package com.example.geststock.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Entité JPA représentant un produit dans le système de gestion de stock.
 *
 * <p>Un produit est l'unité fondamentale du stock. Il possède une quantité courante,
 * un seuil d'alerte (sous lequel une alerte est déclenchée), un prix unitaire,
 * une catégorie et un fournisseur associés.</p>
 *
 * <p><b>Règle métier importante :</b> lorsque la {@code quantiteStock} est inférieure
 * ou égale au {@code seuilAlerte}, le produit est considéré en "rupture de stock"
 * et doit apparaître en alerte sur le tableau de bord.</p>
 *
 * @author GestStock Team
 * @version 1.0
 */
@Entity
@Table(name = "produits")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Produit {

    /**
     * Identifiant unique du produit, généré automatiquement par PostgreSQL.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nom commercial du produit, tel qu'il est affiché dans l'interface.
     */
    @NotBlank(message = "Le nom du produit est obligatoire")
    @Size(min = 2, max = 200, message = "Le nom doit contenir entre 2 et 200 caractères")
    @Column(nullable = false, length = 200)
    private String nom;

    /**
     * Référence unique du produit (code produit, SKU, code-barres interne, etc.).
     * Permet d'identifier un produit de façon non ambiguë, indépendamment de son nom.
     */
    @NotBlank(message = "La référence du produit est obligatoire")
    @Size(max = 100)
    @Column(nullable = false, unique = true, length = 100)
    private String reference;

    /**
     * Description détaillée du produit : caractéristiques, utilisation, etc.
     */
    @Size(max = 1000)
    @Column(length = 1000)
    private String description;

    /**
     * Prix unitaire du produit en monnaie locale (ex: Euros, Francs CFA).
     * Utilisation de BigDecimal pour éviter les erreurs d'arrondi sur les montants.
     */
    @NotNull(message = "Le prix unitaire est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le prix doit être supérieur à 0")
    @Digits(integer = 10, fraction = 2, message = "Le prix ne peut avoir que 2 décimales")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal prixUnitaire;

    /**
     * Quantité actuellement disponible en stock.
     * Mise à jour automatiquement lors des mouvements de stock (entrées/sorties).
     */
    @NotNull(message = "La quantité en stock est obligatoire")
    @Min(value = 0, message = "La quantité ne peut pas être négative")
    @Column(nullable = false)
    private Integer quantiteStock = 0;

    /**
     * Seuil d'alerte de stock.
     * Lorsque {@code quantiteStock <= seuilAlerte}, une alerte est déclenchée
     * pour prévenir le gestionnaire de réapprovisionner.
     */
    @NotNull(message = "Le seuil d'alerte est obligatoire")
    @Min(value = 0, message = "Le seuil d'alerte ne peut pas être négatif")
    @Column(nullable = false)
    private Integer seuilAlerte = 5;

    /**
     * Unité de mesure du produit (ex: "pièce", "kg", "litre", "boîte").
     */
    @Size(max = 50)
    @Column(length = 50)
    private String unite;

    /**
     * Catégorie à laquelle appartient le produit.
     *
     * <p>Relation Many-To-One : plusieurs produits peuvent appartenir à une même catégorie.
     * {@code FetchType.EAGER} : la catégorie est chargée en même temps que le produit
     * (car elle est presque toujours nécessaire pour l'affichage).</p>
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categorie_id")
    private Categorie categorie;

    /**
     * Fournisseur principal du produit.
     *
     * <p>Relation Many-To-One : plusieurs produits peuvent être fournis par le même fournisseur.</p>
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fournisseur_id")
    private Fournisseur fournisseur;

    /**
     * Historique des mouvements de stock liés à ce produit (entrées et sorties).
     * Chargé en LAZY pour ne pas alourdir la requête de liste des produits.
     */
    @OneToMany(mappedBy = "produit", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<MouvementStock> mouvements;

    /**
     * Vérifie si le stock de ce produit est en dessous ou égal au seuil d'alerte.
     *
     * @return {@code true} si le produit est en alerte de stock faible, {@code false} sinon
     */
    public boolean isEnAlerteStock() {
        return this.quantiteStock <= this.seuilAlerte;
    }

    /**
     * Calcule la valeur totale du stock pour ce produit.
     *
     * @return Le résultat de quantiteStock × prixUnitaire
     */
    public BigDecimal getValeurStock() {
        if (prixUnitaire == null) return BigDecimal.ZERO;
        return prixUnitaire.multiply(BigDecimal.valueOf(quantiteStock));
    }
}
