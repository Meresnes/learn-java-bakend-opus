package course.ch07.members;

import course.ch07.errors.ConflictException;
import course.ch07.errors.NotFoundException;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.HexFormat;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** Готовый код. Читатели в памяти. */
@Service
public class MemberStore {

    private final Map<Long, Member> members = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public MemberStore() {
        reset();
    }

    /** Возвращает исходное состояние: один читатель Ann с id 1. Нужен тестам. */
    public synchronized void reset() {
        members.clear();
        sequence.set(0);
        save("Ann", "ann@mail.com", "secret-password", LocalDate.of(2026, 1, 10));
    }

    /** Читатель по id. Нет такого — {@link NotFoundException}. */
    public Member getById(long id) {
        Member member = members.get(id);
        if (member == null) {
            throw new NotFoundException("Member " + id + " not found");
        }
        return member;
    }

    /** Регистрирует читателя. E-mail уже занят (без учёта регистра) — {@link ConflictException}. */
    public synchronized Member register(String name, String email, String password) {
        boolean taken = members.values().stream().anyMatch(m -> m.email().equalsIgnoreCase(email));
        if (taken) {
            throw new ConflictException("Email already registered: " + email);
        }
        return save(name, email, password, LocalDate.now());
    }

    private Member save(String name, String email, String password, LocalDate registeredOn) {
        long id = sequence.incrementAndGet();
        Member member = new Member(id, name, email, hash(password), registeredOn);
        members.put(id, member);
        return member;
    }

    // Пароль никогда не хранят как есть, только его хеш. В главе 11 для этого будет BCrypt.
    private static String hash(String password) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
