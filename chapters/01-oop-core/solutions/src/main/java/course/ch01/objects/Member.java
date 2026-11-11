package course.ch01.objects;

/** Эталон к уроку 3. */
public class Member {

    private final long id;
    private final String name;
    private final String email;

    public Member(long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    // Ошибка 1: было equals(Member) — перегрузка, коллекции её не видят. Нужен equals(Object) + @Override.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Member other)) return false;
        return id == other.id;
    }

    // Ошибка 2: не было hashCode — HashSet раскладывал «равные» объекты по разным корзинам.
    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }

    @Override
    public String toString() {
        return "Member{id=" + id + ", name='" + name + "'}";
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
