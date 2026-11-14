package course.ch11;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import course.ch11.auth.TokenResponse;
import course.ch11.auth.TokenService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.spec.SecretKeySpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Проверки урока 2. Этот файл менять не нужно. */
@DisplayName("Урок 2")
class JwtTest extends SecurityTestBase {

    @Autowired
    private ObjectProvider<TokenService> tokenService;

    @Value("${app.jwt.secret}")
    private String secret;

    private SecretKeySpec key(String base64) {
        return new SecretKeySpec(Base64.getDecoder().decode(base64), "HmacSHA256");
    }

    /** Проверка подписи «со стороны»: тест сам расшифровывает токен тем же секретом. */
    private Jwt decode(String token) {
        return NimbusJwtDecoder.withSecretKey(key(secret)).macAlgorithm(MacAlgorithm.HS256).build().decode(token);
    }

    private String sign(String base64Secret, String subject, Instant issuedAt, Instant expiresAt) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(subject).issuedAt(issuedAt).expiresAt(expiresAt).claim("roles", List.of("ADMIN")).build();
        return new NimbusJwtEncoder(new ImmutableSecret<>(key(base64Secret)))
                .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }

    @Test
    @DisplayName("Шаг 1 · TokenService выдаёт подписанный JWT: имя, роли, срок действия час")
    void step01_issueToken() {
        TokenService service = tokenService.getObject();
        TokenResponse response = service.issue("ann", List.of("USER"));

        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.expiresIn()).isEqualTo(3600);
        Jwt jwt = decode(response.token());
        assertThat(jwt.getSubject()).isEqualTo("ann");
        assertThat(jwt.getClaimAsStringList("roles")).containsExactly("USER");
        assertThat(jwt.getIssuedAt()).isCloseTo(Instant.now(), within(Duration.ofMinutes(1)));
        assertThat(Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt())).isEqualTo(Duration.ofHours(1));
        assertThat(decode(service.issue("admin", List.of("ADMIN")).token()).getClaimAsStringList("roles"))
                .containsExactly("ADMIN");
    }

    private static org.assertj.core.data.TemporalUnitOffset within(Duration duration) {
        return new org.assertj.core.data.TemporalUnitWithinOffset(duration.toSeconds(), java.time.temporal.ChronoUnit.SECONDS);
    }

    @Test
    @DisplayName("Шаг 2 · POST /api/auth/login: верный пароль — токен с ролью; неверный — 401")
    void step02_login() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                        {"username": "admin", "password": "admin-password"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(3600));
        Jwt admin = decode(adminToken());
        assertThat(admin.getSubject()).isEqualTo("admin");
        assertThat(admin.getClaimAsStringList("roles")).as("роли без префикса ROLE_").containsExactly("ADMIN");

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                        {"username": "ann", "password": "wrong-password"}
                        """))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                        {"username": "nobody", "password": "whatever-1"}
                        """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Шаг 3 · запрос с токеном в Authorization: Bearer проходит; без токена, с чужим или просроченным — 401")
    void step03_resourceServer() throws Exception {
        mvc.perform(get("/api/me").header("Authorization", bearer(annToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("ann"))
                .andExpect(jsonPath("$.authorities[0]").value("ROLE_USER"));

        Instant now = Instant.now();
        String expired = sign(secret, "admin", now.minus(Duration.ofHours(2)), now.minus(Duration.ofHours(1)));
        mvc.perform(get("/api/me").header("Authorization", bearer(expired)))
                .andExpect(status().isUnauthorized());

        String otherKey = Base64.getEncoder().encodeToString("some-other-secret-key-for-signing-tokens".getBytes());
        String forged = sign(otherKey, "admin", now, now.plus(Duration.ofHours(1)));
        mvc.perform(get("/api/me").header("Authorization", bearer(forged)))
                .andExpect(status().isUnauthorized());

        mvc.perform(get("/api/me").header("Authorization", bearer("not-a-jwt")))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/me"))
                .andExpect(status().isUnauthorized());
    }
}
