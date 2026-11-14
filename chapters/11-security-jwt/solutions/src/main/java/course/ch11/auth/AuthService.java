package course.ch11.auth;

import course.ch11.account.Account;
import course.ch11.account.AccountResponse;
import course.ch11.account.AccountStore;
import course.ch11.account.Role;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/** Регистрация и вход (эталон). */
@Service
public class AuthService {

    private final AccountStore accounts;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokens;

    public AuthService(AccountStore accounts, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, TokenService tokens) {
        this.accounts = accounts;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokens = tokens;
    }

    // Урок 1, шаг 3
    public AccountResponse register(RegisterRequest request) {
        if (accounts.exists(request.username())) {
            throw new ConflictException("Username " + request.username() + " is already taken");
        }
        accounts.save(new Account(request.username(), passwordEncoder.encode(request.password()), Role.USER));
        return new AccountResponse(request.username(), Role.USER);
    }

    // Урок 2, шаг 2
    public TokenResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(authority -> authority.replaceFirst("^ROLE_", ""))
                .toList();
        return tokens.issue(authentication.getName(), roles);
    }
}
