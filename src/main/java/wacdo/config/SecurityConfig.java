package wacdo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import wacdo.service.CompteService;

@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, CompteService comptes) throws Exception {
        return http
            .authorizeHttpRequests(access -> access
                .requestMatchers("/login", "/wacdo.css", "/error", "/actuator/health").permitAll()
                .anyRequest().access((authentication, contexte) -> {
                    var utilisateur = authentication.get();
                    if (utilisateur instanceof AnonymousAuthenticationToken || !utilisateur.isAuthenticated()) {
                        return new AuthorizationDecision(false);
                    }
                    try {
                        // Relit les droits : une révocation s'applique aussi aux sessions déjà ouvertes.
                        comptes.loadUserByUsername(utilisateur.getName());
                        return new AuthorizationDecision(utilisateur.getAuthorities().stream()
                            .anyMatch(droit -> droit.getAuthority().equals("ROLE_ADMIN")));
                    } catch (UsernameNotFoundException erreur) {
                        return new AuthorizationDecision(false);
                    }
                }))
            .formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/restaurants", true).permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
            .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
}
