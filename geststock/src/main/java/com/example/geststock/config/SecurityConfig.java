package com.example.geststock.config;

import com.example.geststock.service.UtilisateurDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

/**
 * Configuration centrale de Spring Security pour l'application GestStock.
 *
 * <p>Cette classe définit :</p>
 * <ul>
 *   <li>L'encodage des mots de passe (BCrypt)</li>
 *   <li>La page de connexion personnalisée</li>
 *   <li>Les règles d'autorisation par URL et par rôle</li>
 *   <li>La configuration du logout</li>
 * </ul>
 *
 * <p><b>Architecture de Spring Security :</b></p>
 * <pre>
 *   Requête HTTP
 *      ↓
 *   SecurityFilterChain (cette classe)
 *      ↓
 *   DaoAuthenticationProvider
 *      ↓
 *   UtilisateurDetailsService (charge l'utilisateur depuis BDD)
 *      ↓
 *   BCryptPasswordEncoder (compare les mots de passe)
 *      ↓
 *   Session créée si authentification réussie
 * </pre>
 *
 * <p><b>Annotations :</b></p>
 * <ul>
 *   <li>{@code @Configuration}   : déclare cette classe comme source de beans Spring</li>
 *   <li>{@code @EnableWebSecurity}: active la configuration de sécurité web Spring</li>
 * </ul>
 *
 * @author GestStock Team
 * @version 1.0
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    /** Service chargé de récupérer les utilisateurs en base de données pour l'authentification. */
    private final UtilisateurDetailsService utilisateurDetailsService;

    /** Encodeur de mots de passe injecté depuis PasswordEncoderConfig. */
    private final PasswordEncoder passwordEncoder;

    /**
     * Configure le fournisseur d'authentification DAO (Database Access Object).
     *
     * <p>Ce provider fait le lien entre :</p>
     * <ul>
     *   <li>Notre service de chargement des utilisateurs ({@link UtilisateurDetailsService})</li>
     *   <li>Notre encodeur de mot de passe (BCrypt)</li>
     * </ul>
     *
     * <p>Lors d'une tentative de connexion, Spring Security :</p>
     * <ol>
     *   <li>Appelle {@code loadUserByUsername()} pour récupérer l'utilisateur</li>
     *   <li>Utilise {@code passwordEncoder.matches()} pour comparer les mots de passe</li>
     * </ol>
     *
     * @return le fournisseur d'authentification configuré
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(utilisateurDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    /**
     * Expose le gestionnaire d'authentification Spring Security comme bean.
     * Utilisé pour l'authentification programmatique si nécessaire.
     *
     * @param config la configuration d'authentification Spring
     * @return le gestionnaire d'authentification
     * @throws Exception en cas d'erreur de configuration
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Configure la chaîne de filtres de sécurité HTTP.
     *
     * <p>C'est ici que l'on définit les règles d'accès aux différentes URLs de l'application.
     * Les règles sont évaluées dans l'ordre, la première qui correspond est appliquée.</p>
     *
     * <p><b>Règles configurées :</b></p>
     * <ul>
     *   <li>{@code /login}, {@code /css/**}, {@code /js/**} : accessibles sans connexion</li>
     *   <li>Toutes les autres URLs : nécessitent d'être authentifié</li>
     * </ul>
     *
     * @param http l'objet de configuration HTTP Security de Spring
     * @return la chaîne de filtres de sécurité configurée
     * @throws Exception en cas d'erreur de configuration
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Désactivation du CSRF pour les formulaires Thymeleaf (Spring Security gère le token CSRF automatiquement)
            .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))

            // Règles d'autorisation par URL
            .authorizeHttpRequests(auth -> auth
                // Ressources publiques (pas besoin d'être connecté)
                .requestMatchers("/login", "/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()
                // Tout le reste nécessite une authentification
                .anyRequest().authenticated()
            )

            // Configuration de la page de connexion personnalisée
            .formLogin(form -> form
                .loginPage("/login")                    // URL de la page de connexion
                .loginProcessingUrl("/login")           // URL qui traite le formulaire POST
                .defaultSuccessUrl("/dashboard", true)  // Redirection après connexion réussie
                .failureUrl("/login?error=true")        // Redirection après échec (avec paramètre error)
                .usernameParameter("username")          // Nom du champ username dans le formulaire
                .passwordParameter("password")          // Nom du champ password dans le formulaire
                .permitAll()                            // La page de login est accessible par tous
            )

            // Configuration du logout
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout")) // URL de déconnexion
                .logoutSuccessUrl("/login?logout=true")  // Redirection après déconnexion
                .invalidateHttpSession(true)             // Invalide la session HTTP
                .deleteCookies("JSESSIONID")             // Supprime le cookie de session
                .permitAll()
            )

            // Configuration du fournisseur d'authentification
            .authenticationProvider(authenticationProvider());

        return http.build();
    }
}
