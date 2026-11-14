package course.ch09.patterns;

/**
 * УРОК 3, ШАГ 5. Адаптер старой платёжной библиотеки к нашему интерфейсу PaymentProcessor.
 *
 * Теория и задания: chapters/09-architecture/theory/03-patterns.md
 * Проверка шага:    ./gradlew :ch09-architecture:test --tests "*PatternsTest.step05*"
 */
public class LegacyPaymentAdapter implements PaymentProcessor {

    public LegacyPaymentAdapter(LegacyPaymentGateway gateway) {
        // твой код здесь ↓
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. pay — оплатить через старую библиотеку.
    // ════════════════════════════════════════════════════════════════
    @Override
    public PaymentResult pay(String accountId, long amountCents) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }
}
