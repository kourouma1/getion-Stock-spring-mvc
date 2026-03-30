package com.example.geststock.service;

import com.example.geststock.model.MouvementStock;
import com.example.geststock.model.MouvementStock.TypeMouvement;
import com.example.geststock.model.Produit;
import com.example.geststock.repository.MouvementStockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service métier pour la gestion des mouvements de stock.
 *
 * <p>Ce service orchestre l'enregistrement des entrées et sorties de stock,
 * et met à jour automatiquement le stock courant du produit concerné.</p>
 *
 * <p><b>Flux d'un mouvement d'entrée :</b></p>
 * <ol>
 *   <li>Le controller reçoit le formulaire de saisie</li>
 *   <li>Ce service enregistre le mouvement ({@code type = ENTREE})</li>
 *   <li>{@link ProduitService#mettreAJourStock} est appelé avec un delta positif</li>
 *   <li>Le stock du produit est augmenté et sauvegardé</li>
 * </ol>
 *
 * <p><b>Flux d'un mouvement de sortie :</b></p>
 * <ol>
 *   <li>Le controller reçoit le formulaire de saisie</li>
 *   <li>Ce service vérifie que le stock est suffisant</li>
 *   <li>Le mouvement est enregistré ({@code type = SORTIE})</li>
 *   <li>{@link ProduitService#mettreAJourStock} est appelé avec un delta négatif</li>
 * </ol>
 *
 * @author GestStock Team
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
public class MouvementStockService {

    /** Repository d'accès aux mouvements de stock. */
    private final MouvementStockRepository mouvementStockRepository;

    /** Service produit utilisé pour mettre à jour le stock après un mouvement. */
    private final ProduitService produitService;

    /**
     * Récupère tous les mouvements de stock, triés du plus récent au plus ancien.
     *
     * @return liste complète des mouvements
     */
    @Transactional(readOnly = true)
    public List<MouvementStock> findAll() {
        return mouvementStockRepository.findAllByOrderByDateMouvementDesc(PageRequest.of(0, Integer.MAX_VALUE));
    }

    /**
     * Recherche un mouvement par son identifiant.
     *
     * @param id l'identifiant du mouvement
     * @return un Optional contenant le mouvement si trouvé
     */
    @Transactional(readOnly = true)
    public Optional<MouvementStock> findById(Long id) {
        return mouvementStockRepository.findById(id);
    }

    /**
     * Récupère les N derniers mouvements pour le tableau de bord.
     *
     * <p>{@code PageRequest.of(0, n)} crée une requête paginée :</p>
     * <ul>
     *   <li>{@code 0} = première page (index à base 0)</li>
     *   <li>{@code n} = nombre d'éléments maximum à retourner</li>
     * </ul>
     *
     * @param n le nombre de mouvements à récupérer
     * @return les n derniers mouvements de stock
     */
    @Transactional(readOnly = true)
    public List<MouvementStock> findDerniersMovements(int n) {
        return mouvementStockRepository.findAllByOrderByDateMouvementDesc(PageRequest.of(0, n));
    }

    /**
     * Récupère l'historique complet des mouvements d'un produit particulier.
     *
     * @param produitId l'identifiant du produit
     * @return liste des mouvements du produit, du plus récent au plus ancien
     */
    @Transactional(readOnly = true)
    public List<MouvementStock> findByProduit(Long produitId) {
        return mouvementStockRepository.findByProduitIdOrderByDateMouvementDesc(produitId);
    }

    /**
     * Enregistre un nouveau mouvement de stock et met à jour le stock du produit.
     *
     * <p><b>Atomicité :</b> Grâce à {@code @Transactional}, si la mise à jour du stock
     * échoue (ex: stock insuffisant pour une sortie), le mouvement n'est PAS enregistré
     * et toutes les modifications sont annulées (rollback).</p>
     *
     * @param mouvement le mouvement à enregistrer (avec produit, type, quantité et motif)
     * @param username  le nom de l'utilisateur qui effectue le mouvement
     * @return le mouvement sauvegardé avec son ID généré
     * @throws IllegalArgumentException si le stock est insuffisant pour une sortie
     */
    @Transactional
    public MouvementStock enregistrerMouvement(MouvementStock mouvement, String username) {
        // Horodatage du mouvement
        mouvement.setDateMouvement(LocalDateTime.now());

        // Traçabilité : on enregistre qui a effectué le mouvement
        mouvement.setUtilisateurCreateur(username);

        // Calcul du delta de stock selon le type :
        // ENTREE → on ajoute (+quantite)
        // SORTIE → on retire (-quantite)
        int delta = (mouvement.getType() == TypeMouvement.ENTREE)
                ? mouvement.getQuantite()
                : -mouvement.getQuantite();

        // Mise à jour du stock du produit (peut lever IllegalArgumentException si stock < 0)
        Produit produit = mouvement.getProduit();
        produitService.mettreAJourStock(produit, delta);

        // Sauvegarde du mouvement en base de données
        return mouvementStockRepository.save(mouvement);
    }

    /**
     * Récupère les mouvements effectués dans une période donnée.
     *
     * @param debut date-heure de début de la période
     * @param fin   date-heure de fin de la période
     * @return liste des mouvements dans la période
     */
    @Transactional(readOnly = true)
    public List<MouvementStock> findByPeriode(LocalDateTime debut, LocalDateTime fin) {
        return mouvementStockRepository.findByPeriode(debut, fin);
    }

    /**
     * Compte le nombre total de mouvements enregistrés.
     *
     * @return nombre total de mouvements
     */
    @Transactional(readOnly = true)
    public long compter() {
        return mouvementStockRepository.count();
    }
}
