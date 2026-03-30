package com.example.geststock.service;

import com.example.geststock.model.Utilisateur;
import com.example.geststock.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

/**
 * Service d'accès aux données utilisateur pour Spring Security.
 *
 * <p>Cette classe implémente l'interface {@link UserDetailsService} de Spring Security.
 * C'est le "pont" entre la table {@code utilisateurs} de notre base de données
 * et le système d'authentification de Spring Security.</p>
 *
 * <p><b>Rôle dans le processus d'authentification :</b></p>
 * <ol>
 *   <li>L'utilisateur soumet son formulaire de connexion (username + password)</li>
 *   <li>Spring Security appelle {@link #loadUserByUsername(String)} avec le username</li>
 *   <li>Cette méthode charge l'utilisateur depuis la base de données</li>
 *   <li>Spring Security compare le mot de passe soumis avec le hash BCrypt stocké</li>
 *   <li>Si OK : session créée. Si KO : erreur d'authentification.</li>
 * </ol>
 *
 * <p><b>Note sur les rôles :</b> Spring Security exige que les rôles soient des
 * {@link org.springframework.security.core.GrantedAuthority} comme {@link SimpleGrantedAuthority}.
 * Le préfixe {@code ROLE_} est requis pour les vérifications {@code hasRole("ADMIN")}.</p>
 *
 * @author GestStock Team
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
public class UtilisateurDetailsService implements UserDetailsService {

    /** Repository pour accéder aux utilisateurs en base de données. */
    private final UtilisateurRepository utilisateurRepository;

    /** Encodeur BCrypt pour hasher les nouveaux mots de passe. */
    private final PasswordEncoder passwordEncoder;

    /**
     * Charge les détails d'un utilisateur par son nom d'utilisateur.
     *
     * <p>Cette méthode est <b>automatiquement appelée par Spring Security</b> lors
     * de chaque tentative de connexion. Elle ne doit JAMAIS être appelée manuellement
     * dans le code applicatif.</p>
     *
     * <p>Elle retourne un objet {@link UserDetails} contenant :</p>
     * <ul>
     *   <li>Le username (login)</li>
     *   <li>Le mot de passe hashé (BCrypt)</li>
     *   <li>Les autorités/rôles de l'utilisateur</li>
     *   <li>Les flags d'état du compte (enabled, non-locked, etc.)</li>
     * </ul>
     *
     * @param username le nom d'utilisateur saisi dans le formulaire de connexion
     * @return les détails de l'utilisateur pour l'authentification
     * @throws UsernameNotFoundException si aucun utilisateur n'est trouvé avec ce username
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Recherche de l'utilisateur en base de données
        Utilisateur utilisateur = utilisateurRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException(
                "Aucun utilisateur trouvé avec le login : " + username
            ));

        // Conversion du rôle stocké en base (ex: "ROLE_ADMIN") en GrantedAuthority Spring Security
        List<SimpleGrantedAuthority> autorités = Collections.singletonList(
            new SimpleGrantedAuthority(utilisateur.getRole())
        );

        // Retourne un UserDetails standard Spring Security
        // Le 3ème paramètre (enabled) utilise le champ "actif" de notre entité
        return User.builder()
            .username(utilisateur.getUsername())
            .password(utilisateur.getPassword()) // déjà hashé en BCrypt
            .authorities(autorités)
            .disabled(!utilisateur.isActif()) // désactivé si le compte est inactif
            .build();
    }

    /**
     * Crée un nouvel utilisateur en base de données avec son mot de passe hashé.
     *
     * <p><b>Sécurité :</b> Le mot de passe est toujours hashé via BCrypt avant la persistance.
     * Il ne faut JAMAIS stocker de mot de passe en clair en base de données.</p>
     *
     * @param utilisateur l'entité utilisateur à créer (avec le mot de passe en clair)
     * @return l'utilisateur sauvegardé avec mot de passe hashé et ID généré
     * @throws IllegalArgumentException si le username est déjà pris
     */
    @Transactional
    public Utilisateur creerUtilisateur(Utilisateur utilisateur) {
        if (utilisateurRepository.existsByUsername(utilisateur.getUsername())) {
            throw new IllegalArgumentException("Le login '" + utilisateur.getUsername() + "' est déjà utilisé.");
        }
        // Hash du mot de passe avec BCrypt avant la sauvegarde
        utilisateur.setPassword(passwordEncoder.encode(utilisateur.getPassword()));
        return utilisateurRepository.save(utilisateur);
    }

    /**
     * Récupère la liste de tous les utilisateurs.
     *
     * @return liste de tous les comptes utilisateurs
     */
    @Transactional(readOnly = true)
    public List<Utilisateur> findAll() {
        return utilisateurRepository.findAll();
    }
}
