package com.example.geststock.config;

import com.example.geststock.model.Categorie;
import com.example.geststock.model.Fournisseur;
import com.example.geststock.model.Produit;
import com.example.geststock.model.Utilisateur;
import com.example.geststock.repository.CategorieRepository;
import com.example.geststock.repository.FournisseurRepository;
import com.example.geststock.repository.ProduitRepository;
import com.example.geststock.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

/**
 * Classe de configuration pour l'initialisation des données par défaut.
 *
 * <p>Cette classe est annotée {@code @Configuration} et contient un {@code @Bean}
 * de type {@link CommandLineRunner}. Ce runner est exécuté automatiquement par Spring Boot
 * <b>une seule fois après le démarrage complet de l'application</b>, si la base de données
 * est vide.</p>
 *
 * <p><b>Pourquoi utiliser CommandLineRunner et non data.sql ?</b></p>
 * <ul>
 *   <li>{@code data.sql} : fichier SQL statique, exécuté tel quel. Ne peut pas utiliser BCrypt.</li>
 *   <li>{@code CommandLineRunner} : code Java, peut utiliser le {@link PasswordEncoder} pour
 *       hacher les mots de passe correctement avant de les insérer.</li>
 * </ul>
 *
 * <p><b>Données créées au démarrage si la BDD est vide :</b></p>
 * <ul>
 *   <li>1 utilisateur administrateur (login: {@code admin}, mot de passe: {@code admin123})</li>
 *   <li>5 catégories de produits</li>
 *   <li>3 fournisseurs</li>
 *   <li>8 produits d'exemple</li>
 * </ul>
 *
 * @author GestStock Team
 * @version 1.0
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final UtilisateurRepository utilisateurRepository;
    private final CategorieRepository categorieRepository;
    private final FournisseurRepository fournisseurRepository;
    private final ProduitRepository produitRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Bean CommandLineRunner exécuté au démarrage de l'application.
     *
     * <p>Vérifie si la base de données est vide avant d'insérer les données.
     * Cela garantit que les données ne sont insérées qu'une seule fois,
     * même si l'application est redémarrée plusieurs fois.</p>
     *
     * @return un CommandLineRunner qui initialise les données si nécessaire
     */
    @Bean
    public CommandLineRunner initData() {
        return args -> {
            log.info("========================================");
            log.info("Vérification des données initiales...");

            // --- Initialisation de l'utilisateur admin ---
            if (utilisateurRepository.count() == 0) {
                log.info("Création du compte administrateur par défaut...");

                Utilisateur admin = new Utilisateur();
                admin.setUsername("admin");
                // Le mot de passe est haché avec BCrypt avant l'insertion
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setNomComplet("Administrateur GestStock");
                admin.setRole("ROLE_ADMIN");
                admin.setActif(true);
                utilisateurRepository.save(admin);

                log.info("✓ Utilisateur admin créé (login: admin, mdp: admin123)");
            }

            // --- Initialisation des catégories ---
            if (categorieRepository.count() == 0) {
                log.info("Création des catégories initiales...");

                Categorie electronique = new Categorie(null, "Électronique", "Matériel informatique, électronique grand public", null);
                Categorie mobilier     = new Categorie(null, "Mobilier de bureau", "Bureaux, chaises, armoires et rangements", null);
                Categorie fournitures  = new Categorie(null, "Fournitures de bureau", "Papeterie, consommables et accessoires de bureau", null);
                Categorie hygiene      = new Categorie(null, "Hygiène et entretien", "Produits nettoyants, désinfectants, hygiène", null);
                Categorie reseau       = new Categorie(null, "Réseau et câblage", "Câbles, switches, routeurs et accessoires réseau", null);

                categorieRepository.save(electronique);
                categorieRepository.save(mobilier);
                categorieRepository.save(fournitures);
                categorieRepository.save(hygiene);
                categorieRepository.save(reseau);

                log.info("✓ 5 catégories créées");

                // --- Initialisation des fournisseurs ---
                log.info("Création des fournisseurs initiaux...");

                Fournisseur techPro = new Fournisseur(null, "TechPro Distribution", "contact@techpro.fr",
                        "+33 1 42 00 11 22", "15 rue de la République, 75001 Paris", null);
                Fournisseur officeWorld = new Fournisseur(null, "OfficeWorld SARL", "commandes@officeworld.fr",
                        "+33 3 20 55 88 99", "22 avenue Foch, 59000 Lille", null);
                Fournisseur cleanSupply = new Fournisseur(null, "CleanSupply Pro", "ventes@cleansupply.fr",
                        "+33 4 72 33 44 55", "8 quai Perrache, 69002 Lyon", null);

                fournisseurRepository.save(techPro);
                fournisseurRepository.save(officeWorld);
                fournisseurRepository.save(cleanSupply);

                log.info("✓ 3 fournisseurs créés");

                // Recharge les catégories depuis la BDD pour avoir les IDs
                electronique = categorieRepository.findByNom("Électronique").orElse(electronique);
                mobilier     = categorieRepository.findByNom("Mobilier de bureau").orElse(mobilier);
                fournitures  = categorieRepository.findByNom("Fournitures de bureau").orElse(fournitures);
                reseau       = categorieRepository.findByNom("Réseau et câblage").orElse(reseau);
                techPro      = fournisseurRepository.findByEmail("contact@techpro.fr").orElse(techPro);
                officeWorld  = fournisseurRepository.findByEmail("commandes@officeworld.fr").orElse(officeWorld);

                // --- Initialisation des produits ---
                log.info("Création des produits initiaux...");

                creerProduit("Dell Inspiron 15", "DELL-INS-15", "Ordinateur portable Dell Inspiron 15 - Intel Core i5",
                        new BigDecimal("450000"), 12, 3, "pièce", electronique, techPro);

                creerProduit("Écran HP 24 pouces", "HP-MON-24", "Moniteur Full HD 24 pouces – HP V244",
                        new BigDecimal("125000"), 8, 2, "pièce", electronique, techPro);

                creerProduit("Clavier sans fil Logitech", "LOG-KB-MK275", "Combo clavier + souris sans fil Logitech MK275",
                        new BigDecimal("18500"), 25, 5, "pièce", electronique, techPro);

                creerProduit("Bureau Standard L-Shaped", "MOB-BURL-001", "Bureau en L 160cm x 120cm - Chêne clair",
                        new BigDecimal("85000"), 4, 2, "pièce", mobilier, officeWorld);

                creerProduit("Chaise de bureau ergonomique", "MOB-CHZ-ERG", "Chaise ergonomique avec appui-tête réglable",
                        new BigDecimal("55000"), 2, 3, "pièce", mobilier, officeWorld);

                creerProduit("Ramette papier A4 (500 feuilles)", "PAP-A4-500", "Papier blanc A4 80g/m² - Ramette de 500 feuilles",
                        new BigDecimal("3500"), 150, 20, "ramette", fournitures, officeWorld);

                creerProduit("Stylo bille BIC (lot 50)", "PAP-BIC-50", "Lot de 50 stylos bille BIC cristal bleu",
                        new BigDecimal("4500"), 30, 5, "lot", fournitures, officeWorld);

                creerProduit("Câble RJ45 Cat6 (5m)", "NET-CAB-RJ45-5", "Câble réseau RJ45 catégorie 6 - 5 mètres",
                        new BigDecimal("2500"), 0, 10, "pièce", reseau, techPro);

                log.info("✓ 8 produits créés");
            }

            log.info("Initialisation terminée. Application prête.");
            log.info("URL : http://localhost:8080 | Login : admin | Mot de passe : admin123");
            log.info("========================================");
        };
    }

    /**
     * Méthode utilitaire privée pour créer et sauvegarder un produit.
     *
     * <p>Factorisée pour éviter la répétition lors de la création des produits d'exemple.</p>
     *
     * @param nom          nom du produit
     * @param reference    référence unique
     * @param description  description du produit
     * @param prix         prix unitaire
     * @param stock        quantité initiale en stock
     * @param seuil        seuil d'alerte de stock
     * @param unite        unité de mesure
     * @param categorie    catégorie associée
     * @param fournisseur  fournisseur associé
     */
    private void creerProduit(String nom, String reference, String description,
                               BigDecimal prix, int stock, int seuil, String unite,
                               Categorie categorie, Fournisseur fournisseur) {
        Produit p = new Produit();
        p.setNom(nom);
        p.setReference(reference);
        p.setDescription(description);
        p.setPrixUnitaire(prix);
        p.setQuantiteStock(stock);
        p.setSeuilAlerte(seuil);
        p.setUnite(unite);
        p.setCategorie(categorie);
        p.setFournisseur(fournisseur);
        produitRepository.save(p);
    }
}
