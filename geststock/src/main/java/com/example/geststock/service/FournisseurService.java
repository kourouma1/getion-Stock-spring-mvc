package com.example.geststock.service;

import com.example.geststock.model.Fournisseur;
import com.example.geststock.repository.FournisseurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service métier pour la gestion des fournisseurs.
 *
 * <p>Fournit les opérations CRUD et les validations métier (unicité de l'email, etc.)
 * pour les fournisseurs de l'application.</p>
 *
 * @author GestStock Team
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
public class FournisseurService {

    /** Repository d'accès aux données des fournisseurs, injecté par le constructeur. */
    private final FournisseurRepository fournisseurRepository;

    /**
     * Récupère la liste complète de tous les fournisseurs.
     *
     * @return liste de tous les fournisseurs
     */
    @Transactional(readOnly = true)
    public List<Fournisseur> findAll() {
        return fournisseurRepository.findAll();
    }

    /**
     * Recherche un fournisseur par son identifiant.
     *
     * @param id l'identifiant du fournisseur
     * @return un Optional contenant le fournisseur si trouvé
     */
    @Transactional(readOnly = true)
    public Optional<Fournisseur> findById(Long id) {
        return fournisseurRepository.findById(id);
    }

    /**
     * Recherche des fournisseurs par mot-clé dans le nom.
     *
     * @param motCle le terme de recherche
     * @return liste des fournisseurs correspondants
     */
    @Transactional(readOnly = true)
    public List<Fournisseur> rechercher(String motCle) {
        if (motCle == null || motCle.isBlank()) {
            return fournisseurRepository.findAll();
        }
        return fournisseurRepository.findByNomContainingIgnoreCase(motCle);
    }

    /**
     * Sauvegarde un fournisseur (création ou modification).
     *
     * <p>Valide l'unicité de l'email avant la persistance.
     * Lors d'une modification, l'email actuel du fournisseur est exlu de la vérification.</p>
     *
     * @param fournisseur l'entité à sauvegarder
     * @return le fournisseur sauvegardé avec son ID
     * @throws IllegalArgumentException si l'email est déjà utilisé par un autre fournisseur
     */
    @Transactional
    public Fournisseur sauvegarder(Fournisseur fournisseur) {
        // Validation de l'unicité de l'email uniquement s'il est renseigné
        if (fournisseur.getEmail() != null && !fournisseur.getEmail().isBlank()) {
            if (fournisseur.getId() == null && fournisseurRepository.existsByEmail(fournisseur.getEmail())) {
                throw new IllegalArgumentException("L'email '" + fournisseur.getEmail() + "' est déjà utilisé.");
            }
            if (fournisseur.getId() != null && fournisseurRepository.existsByEmailAndIdNot(fournisseur.getEmail(), fournisseur.getId())) {
                throw new IllegalArgumentException("L'email '" + fournisseur.getEmail() + "' est déjà utilisé par un autre fournisseur.");
            }
        }
        return fournisseurRepository.save(fournisseur);
    }

    /**
     * Supprime un fournisseur par son identifiant.
     *
     * @param id l'identifiant du fournisseur à supprimer
     */
    @Transactional
    public void supprimer(Long id) {
        fournisseurRepository.deleteById(id);
    }

    /**
     * Compte le nombre total de fournisseurs.
     *
     * @return le nombre de fournisseurs enregistrés
     */
    @Transactional(readOnly = true)
    public long compter() {
        return fournisseurRepository.count();
    }
}
