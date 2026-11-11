package course.ch01.objects;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Урок 3 · equals/hashCode, records")
class ObjectsTest {

    @Test
    @DisplayName("Шаг 1 · Member — List.contains использует equals(Object) (исправить)")
    void step01_memberListContains() {
        List<Member> members = List.of(new Member(1, "Ann", "ann@mail.com"));
        assertThat(members.contains(new Member(1, "Ann B.", "new@mail.com")))
                .as("тот же id — тот же читатель. Подсказка: какой тип параметра у Object.equals?")
                .isTrue();
    }

    @Test
    @DisplayName("Шаг 1 · Member — HashSet и HashMap (исправить)")
    void step01_memberHashing() {
        Set<Member> set = new HashSet<>();
        set.add(new Member(1, "Ann", "a@mail.com"));
        set.add(new Member(1, "Ann", "a@mail.com"));
        set.add(new Member(2, "Bob", "b@mail.com"));
        assertThat(set).as("дубликаты по id не должны попадать в Set — нужен hashCode").hasSize(2);

        Map<Member, String> roles = new HashMap<>();
        roles.put(new Member(7, "Kate", "k@mail.com"), "ADMIN");
        assertThat(roles.get(new Member(7, "Kate", "k@mail.com"))).isEqualTo("ADMIN");
    }

    @Test
    @DisplayName("Шаг 2 · Member.toString без e-mail")
    void step02_memberToString() {
        String s = new Member(1, "Ann", "ann@mail.com").toString();
        assertThat(s).isEqualTo("Member{id=1, name='Ann'}");
        assertThat(s).as("персональные данные не должны попадать в логи").doesNotContain("ann@mail.com");
    }

    @Test
    @DisplayName("Шаг 3 · Isbn — нормализация и равенство")
    void step03_isbn() {
        Isbn a = new Isbn("978-0-13-235088-4");
        Isbn b = new Isbn("9780132350884");
        assertThat(a.value()).isEqualTo("9780132350884");
        assertThat(a).as("record сравнивается по значению").isEqualTo(b);
        assertThat(a.prefix()).isEqualTo("978");
        assertThat(new Isbn("979 1 234 56789 0").value()).isEqualTo("9791234567890");
    }

    @Test
    @DisplayName("Шаг 3 · Isbn — валидация")
    void step03_isbnValidation() {
        assertThatThrownBy(() -> new Isbn(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Isbn("123")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Isbn("978-0-13-23508X-4")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Шаг 4 · Money — конструктор, равенство, toString")
    void step04_moneyBasics() {
        Money m = new Money(1234, "rub");
        assertThat(m.currency()).as("валюта в верхнем регистре").isEqualTo("RUB");
        assertThat(m).isEqualTo(Money.rub(1234));
        assertThat(m.toString()).isEqualTo("12.34 RUB");
        assertThat(new Money(-50, "USD").toString()).isEqualTo("-0.50 USD");
        assertThatThrownBy(() -> new Money(1, null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Money(1, "RU")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Шаг 4 · Money — plus и times не меняют исходный объект")
    void step04_moneyOperations() {
        Money price = Money.rub(250);
        assertThat(price.times(3)).isEqualTo(Money.rub(750));
        assertThat(price.plus(Money.rub(50))).isEqualTo(Money.rub(300));
        assertThat(price).as("исходный объект неизменен").isEqualTo(Money.rub(250));
        assertThatThrownBy(() -> price.plus(new Money(1, "USD")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Шаг 5 · Order — защитная копия списка (исправить)")
    void step05_orderDefensiveCopy() {
        List<String> source = new ArrayList<>(List.of("book"));
        Order order = new Order("1", source);
        source.add("hacked");
        assertThat(order.items()).as("изменение исходного списка не должно влиять на заказ").containsExactly("book");
        assertThatThrownBy(() -> order.items().add("x"))
                .as("items() должен быть неизменяемым")
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
