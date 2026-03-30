package com.example.geststock.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entité JPA représentant un mouvement de stock (entrée ou sortie).
 *
 * <p>Chaque fois qu'un produit est ajouté au stock (livraison, retour fournisseur)
 * ou retiré du stock (vente, perte, transfert), un mouvement est enregistré.
 * Cet historique permet de tracer l'évolution du stock et de justifier
 * les niveaux de quantité à tout moment.</p>
 *
 * <p><b>Types de mouvement :</b></p>
 * <ul>
 *   <li>{@code ENTREE} : ajout de quantité (augmente le stock)</li>
 *   <li>{@code SORTIE} : retrait de quantité (diminue le stock)</li>
 * </ul>
 *
 * @author GestStock Team
 * @version 1.0
 */
@Entity
@Table(name = "mouvements_stock")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MouvementStock {

    /**
     * Enumération des types de mouvement de stock.
     * Stockée en base sous forme de chaîne de caractères (STRING) pour la lisibilité.
     */
    public enum TypeMouvement {
        /** Réception d'une livraison ou retour d'un article */
        ENTREE,
        /** Vente, consommation ou perte d'un article */
        SORTIE
    }

    /**
     * Identifiant unique du mouvement, généré automatiquement par PostgreSQL.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Produit concerné par ce mouvement de stock.
     *
     * <p>Relation Many-To-One : plusieurs mouvements peuvent concerner le même produit.
     * {@code nullable = false} : tout mouvement doit être lié à un produit existant.</p>
     */
    @NotNull(message = "Le produit est obligatoire")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "produit_id", nullable = false)
    private Produit produit;

    /**
     * Type du mouvement : ENTREE (ajout) ou SORTIE (retrait).
     * Stocké en tant que chaîne de caractères en base de données.
     */
    @NotNull(message = "Le type de mouvement est obligatoire")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TypeMouvement type;

    /**
     * Quantité de produit concernée par le mouvement.
     * Doit être strictement positive.
     */
    @NotNull(message = "La quantité est obligatoire")
    @Min(value = 1, message = "La quantité doit être au moins de 1")
    @Column(nullable = false)
    private Integer quantite;

    /**
     * Date et heure à laquelle le mouvement a été enregistré.
     * Initialisé automatiquement à la date et heure courantes lors de la création.
     */
    @Column(nullable = false)
    private LocalDateTime dateMouvement = LocalDateTime.now();

    /**
     * Motif ou raison du mouvement de stock.
     * Exemples : "Livraison fournisseur X", "Vente client Y", "Inventaire correctif".
     */
    @Size(max = 500, message = "Le motif ne peut pas dépasser 500 caractères")
    @Column(length = 500)
    private String motif;

    /**
     * Nom de l'utilisateur ayant enregistré le mouvement.
     * Enregistré au moment de la saisie depuis le contexte de sécurité Spring Security.
     */
    @Size(max = 100)
    @Column(length = 100)
    private String utilisateurCreateur;
}
