package course.ch01.objects;

// ════════════════════════════════════════════════════════════════
// ШАГ 1. Member — ИСПРАВЬ БАГ: читатели с одинаковым id должны считаться равными (ШАГ 1) и добавь toString (ШАГ 2).
// ════════════════════════════════════════════════════════════════
public class Member {

    private final long id;
    private final String name;
    private final String email;

    public Member(long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public boolean equals(Member other) {
        return other != null && id == other.id;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}
