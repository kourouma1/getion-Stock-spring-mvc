package com.example.geststock.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Configuration dédiée à l'encodage des mots de passe.
 *
 * <p><b>Pourquoi une classe séparée ?</b></p>
 * <p>Spring Boot détecte une dépendance circulaire si le bean {@link PasswordEncoder}
 * est défini dans {@link SecurityConfig} :</p>
 * <pre>
 *   SecurityConfig           → dépend de → UtilisateurDetailsService
 *   UtilisateurDetailsService → dépend de → PasswordEncoder
 *   PasswordEncoder           → défini dans → SecurityConfig  ← ⚠️ CYCLE !
 * </pre>
 *
 * <p>En séparant le bean {@link PasswordEncoder} dans cette classe indépendante,
 * Spring peut l'instancier <b>avant</b> {@link SecurityConfig} et
 * {@link UtilisateurDetailsService}, ce qui brise le cycle.</p>
 *
 * <p><b>Leçon :</b> Les beans utilitaires partagés (encodeur, convertisseur, etc.)
 * doivent toujours être isolés dans leurs propres classes {@code @Configuration}
 * pour éviter les cycles de dépendances.</p>
 *
 * @author GestStock Team
 * @version 1.0
 */
@Configuration
public class PasswordEncoderConfig {

    /**
     * Fournit le bean {@link PasswordEncoder} basé sur BCrypt.
     *
     * <p>BCrypt est un algorithme de hachage adaptatif conçu pour les mots de passe :</p>
     * <ul>
     *   <li>Intègre un sel (salt) aléatoire automatiquement → pas d'attaque par table arc-en-ciel</li>
     *   <li>Facteur de coût réglable (10 par défaut) → environ 100ms par hash, ralentit le brute-force</li>
     *   <li>Même mot de passe → hashes différents à chaque fois (grâce au sel)</li>
     * </ul>
     *
     * @return une instance de {@link BCryptPasswordEncoder} avec le coût par défaut (10)
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
