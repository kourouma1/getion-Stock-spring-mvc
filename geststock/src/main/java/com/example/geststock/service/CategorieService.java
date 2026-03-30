package com.example.geststock.service;

import com.example.geststock.model.Categorie;
import com.example.geststock.repository.CategorieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service métier pour la gestion des catégories de produits.
 *
 * <p>Cette classe contient toute la logique métier liée aux catégories.
 * Elle fait le lien entre les controllers (couche web) et le repository (couche données).</p>
 *
 * <p><b>Principe de responsabilité unique :</b> Ce service ne s'occupe QUE des catégories.
 * Les validations métier (unicité du nom, etc.) sont ici, pas dans le controller.</p>
 *
 * <p>Annotations Spring utilisées :</p>
 * <ul>
 *   <li>{@code @Service}           : marque cette classe comme un service Spring (bean géré)</li>
 *   <li>{@code @RequiredArgsConstructor} : Lombok génère un constructeur avec les champs {@code final}</li>
 *   <li>{@code @Transactional}     : garantit que les opérations de modification sont atomiques</li>
 * </ul>
 *
 * @author GestStock Team
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
public class CategorieService {

    /**
     * Repository injecté par le constructeur (injection de dépendances Spring).
     * Le mot-clé {@code final} combiné à {@code @RequiredArgsConstructor} de Lombok
     * garantit l'injection via constructeur (bonne pratique recommandée par Spring).
     */
    private final CategorieRepository categorieRepository;

    /**
     * Récupère toutes les catégories enregistrées en base de données.
     *
     * <p>Méthode de lecture seule, pas de transaction d'écriture nécessaire.
     * L'annotation {@code readOnly = true} améliore les performances en désactivant
     * la détection des changements (dirty checking) d'Hibernate.</p>
     *
     * @return liste de toutes les catégories (pode être vide, jamais null)
     */
    @Transactional(readOnly = true)
    public List<Categorie> findAll() {
        return categorieRepository.findAll();
    }

    /**
     * Recherche une catégorie par son identifiant unique.
     *
     * @param id l'identifiant de la catégorie à chercher
     * @return un Optional contenant la catégorie si elle existe
     * @throws jakarta.persistence.EntityNotFoundException si la catégorie n'existe pas
     */
    @Transactional(readOnly = true)
    public Optional<Categorie> findById(Long id) {
        return categorieRepository.findById(id);
    }

    /**
     * Recherche des catégories dont le nom contient le mot-clé donné.
     *
     * @param motCle le terme de recherche (insensible à la casse)
     * @return liste des catégories correspondantes
     */
    @Transactional(readOnly = true)
    public List<Categorie> rechercher(String motCle) {
        if (motCle == null || motCle.isBlank()) {
            return categorieRepository.findAll();
        }
        return categorieRepository.findByNomContainingIgnoreCase(motCle);
    }

    /**
     * Crée une nouvelle catégorie en base de données.
     *
     * <p><b>Validation métier :</b> Vérifie qu'aucune catégorie n'a déjà ce nom
     * avant la création. Lance une exception si le nom est déjà pris.</p>
     *
     * <p>L'annotation {@code @Transactional} (sans readOnly) garantit que si
     * une erreur survient, aucune modification n'est enregistrée (rollback automatique).</p>
     *
     * @param categorie l'entité à persister
     * @return la catégorie sauvegardée avec son ID généré
     * @throws IllegalArgumentException si le nom de la catégorie existe déjà
     */
    @Transactional
    public Categorie sauvegarder(Categorie categorie) {
        // Vérification de l'unicité du nom lors de la création
        if (categorie.getId() == null && categorieRepository.existsByNom(categorie.getNom())) {
            throw new IllegalArgumentException("Une catégorie avec le nom '" + categorie.getNom() + "' existe déjà.");
        }
        // Vérification de l'unicité lors de la modification
        if (categorie.getId() != null && categorieRepository.existsByNomAndIdNot(categorie.getNom(), categorie.getId())) {
            throw new IllegalArgumentException("Une autre catégorie porte déjà le nom '" + categorie.getNom() + "'.");
        }
        return categorieRepository.save(categorie);
    }

    /**
     * Supprime une catégorie par son identifiant.
     *
     * <p><b>Précondition :</b> La catégorie ne doit idéalement pas avoir de produits associés.
     * En production, il faudrait vérifier cette contrainte avant la suppression.</p>
     *
     * @param id l'identifiant de la catégorie à supprimer
     * @throws org.springframework.dao.EmptyResultDataAccessException si l'ID n'existe pas
     */
    @Transactional
    public void supprimer(Long id) {
        categorieRepository.deleteById(id);
    }

    /**
     * Compte le nombre total de catégories enregistrées.
     * Utilisé pour les statistiques du tableau de bord.
     *
     * @return le nombre total de catégories
     */
    @Transactional(readOnly = true)
    public long compter() {
        return categorieRepository.count();
    }
}
