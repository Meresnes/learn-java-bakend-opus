package course.ch11;

import course.ch11.account.Account;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Проверки урока 1. Этот файл менять не нужно. */
@DisplayName("Урок 1")
class SecurityBasicsTest extends SecurityTestBase {

    @Autowired
    private ObjectProvider<PasswordEncoder> passwordEncoder;

    @Autowired
    private ObjectProvider<UserDetailsService> userDetailsService;

    @Test
    @DisplayName("Шаг 1 · открытые адреса доступны всем, остальные — только после входа (401)")
    void step01_filterChain() throws Exception {
        mvc.perform(get("/api/public/hello"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hello from the library"))
                .andExpect(header().doesNotExist("Set-Cookie"));
        mvc.perform(get("/api/me"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/stats"))
                .andExpect(status().isUnauthorized());
        // Адреса регистрации и входа открыты: пустое тело доходит до проверки полей и получает 400, а не 401.
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Шаг 2 · пароли хранятся хешами BCrypt; пользователь находится по имени со своей ролью")
    void step02_usersAndPasswords() {
        PasswordEncoder encoder = passwordEncoder.getIfAvailable();
        assertThat(encoder).as("в контейнере нет бина PasswordEncoder").isNotNull();
        String hash = accounts.findByUsername("ann").map(Account::passwordHash).orElseThrow();
        assertThat(hash).as("хеш BCrypt начинается с $2").startsWith("$2").doesNotContain("ann-password");
        assertThat(encoder.matches("ann-password", hash)).isTrue();
        assertThat(encoder.encode("same")).as("у BCrypt каждый хеш со своей солью")
                .isNotEqualTo(encoder.encode("same"));

        UserDetailsService users = userDetailsService.getIfAvailable();
        assertThat(users).as("в контейнере нет бина UserDetailsService").isNotNull();
        UserDetails admin = users.loadUserByUsername("admin");
        assertThat(admin.getUsername()).isEqualTo("admin");
        assertThat(admin.getPassword()).as("пароль пользователя — хеш из AccountStore")
                .isEqualTo(accounts.findByUsername("admin").orElseThrow().passwordHash());
        assertThat(admin.getAuthorities()).extracting(GrantedAuthority::getAuthority).containsExactly("ROLE_ADMIN");
        assertThat(users.loadUserByUsername("ann").getAuthorities())
                .extracting(GrantedAuthority::getAuthority).containsExactly("ROLE_USER");
        assertThatThrownBy(() -> users.loadUserByUsername("nobody"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    @Test
    @DisplayName("Шаг 3 · регистрация: 201 и роль USER, пароль хешируется; занятое имя — 409")
    void step03_register() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
                        {"username": "bob", "password": "bob-password-1"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("bob"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        Account bob = accounts.findByUsername("bob").orElseThrow(() -> new AssertionError("bob не сохранён"));
        assertThat(bob.passwordHash()).startsWith("$2");
        assertThat(passwordEncoder.getObject().matches("bob-password-1", bob.passwordHash())).isTrue();

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
                        {"username": "ann", "password": "another-password"}
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("ann")));
        assertThat(passwordEncoder.getObject().matches("ann-password", accounts.findByUsername("ann").orElseThrow().passwordHash()))
                .as("пароль ann не изменился").isTrue();
    }
}
