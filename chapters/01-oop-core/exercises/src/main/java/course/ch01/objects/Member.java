package course.ch01.objects;

import java.util.Objects;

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

    @Override
    public String toString() {
        return "Member{id=%d, name='%s'}".formatted(getId(),getName());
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


    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Member member = (Member) o;
        return id == member.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
