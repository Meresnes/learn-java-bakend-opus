package hub.user;

import hub.common.Errors;
import hub.config.AppProperties;
import hub.user.AuthDtos.LoginRequest;
import hub.user.AuthDtos.RegisterRequest;
import hub.user.AuthDtos.TokenResponse;
import hub.user.AuthDtos.UserResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/** Регистрация, вход, текущий пользователь (этап 2). */
@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;
    private final AppProperties properties;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager,
                       JwtEncoder jwtEncoder, AppProperties properties) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtEncoder = jwtEncoder;
        this.properties = properties;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (users.existsByUsername(request.username())) {
            throw new Errors.Conflict("Username " + request.username() + " is already taken");
        }
        User user = users.save(new User(request.username(), passwordEncoder.encode(request.password()), Role.USER));
        return UserResponse.of(user);
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));
        User user = users.findByUsername(request.username()).orElseThrow();
        // Время выдачи — настоящее, а не из Clock: проверка срока токена в Spring Security
        // смотрит на системные часы, и токен из «прошлого» тестов был бы сразу просрочен.
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("library-hub")
                .subject(user.getUsername())
                .issuedAt(now)
                .expiresAt(now.plus(properties.jwt().ttl()))
                .claim("role", user.getRole().name())
                .build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
        return new TokenResponse(token, properties.jwt().ttl().toSeconds(), user.getUsername(), user.getRole());
    }

    @Transactional(readOnly = true)
    public UserResponse me(String username) {
        return UserResponse.of(current(username));
    }

    /** Пользователь по имени из токена. */
    @Transactional(readOnly = true)
    public User current(String username) {
        return users.findByUsername(username)
                .orElseThrow(() -> new Errors.NotFound("User " + username + " not found"));
    }
}
