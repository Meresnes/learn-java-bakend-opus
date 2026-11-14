# Шпаргалка · Глава 11

## Зависимости

```kotlin
implementation("org.springframework.boot:spring-boot-starter-security")
implementation("org.springframework.boot:spring-boot-starter-oauth2-resource-server")   // JWT
testImplementation("org.springframework.security:spring-security-test")
```

## Цепочка фильтров

```java
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain api(HttpSecurity http, JwtAuthenticationConverter jwtConverter) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                    .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/auth/**").permitAll()
                    .requestMatchers("/api/admin/**").hasRole("ADMIN")
                    .anyRequest().authenticated())
            .oauth2ResourceServer(o -> o.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtConverter)));
        return http.build();
    }

    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    AuthenticationManager authenticationManager(UserDetailsService users, PasswordEncoder encoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(users);
        provider.setPasswordEncoder(encoder);
        return new ProviderManager(provider);
    }
}
```

## Пользователи

```java
User.withUsername(name).password(hash).roles("ADMIN").build();   // право ROLE_ADMIN
```

## JWT (HS256)

```java
SecretKey key = new SecretKeySpec(Base64.getDecoder().decode(secret), "HmacSHA256");
JwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
JwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();

JwtClaimsSet claims = JwtClaimsSet.builder()
        .subject(username).issuedAt(now).expiresAt(now.plus(ttl)).claim("roles", roles).build();
String token = encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
        .getTokenValue();

JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
authorities.setAuthoritiesClaimName("roles");
authorities.setAuthorityPrefix("ROLE_");
```

## Вход

```java
Authentication auth = authenticationManager.authenticate(
        UsernamePasswordAuthenticationToken.unauthenticated(username, password));
```

## Права на методах

```java
@PreAuthorize("hasRole('ADMIN')")
@PreAuthorize("#username == authentication.name or hasRole('ADMIN')")
```

## CORS

```java
CorsConfiguration config = new CorsConfiguration();
config.setAllowedOrigins(List.of("http://localhost:5173"));
config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
```

## Коды

| Ситуация | Код |
|---|---|
| нет токена, токен плохой или просрочен, неверный пароль | 401 |
| вошёл, но нет прав | 403 |
