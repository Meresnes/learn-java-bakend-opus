package course.ch13.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Правила безопасности. Правила доступа и проверка JWT готовы (глава 11).
 *
 * Теория и задания: chapters/13-react-integration/theory/01-api-contract.md (шаги 2 и 3)
 * Проверка:         ./gradlew :ch13-react-integration:test --tests "*ApiContractTest"
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain api(HttpSecurity http, JwtAuthenticationConverter jwtConverter) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/books").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtConverter)));

        // ════════════════════════════════════════════════════════════════
        // ШАГ 2. Ответы 401 и 403 в формате ProblemDetail.
        // ШАГ 3. CORS для фронтенда.
        // Твой код здесь ↓ (можно менять и цепочку выше)
        // ════════════════════════════════════════════════════════════════

        return http.build();
    }
}
