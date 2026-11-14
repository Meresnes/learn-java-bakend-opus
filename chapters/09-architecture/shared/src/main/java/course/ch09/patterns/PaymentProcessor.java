package course.ch09.patterns;

/** Готовый код. Наш интерфейс оплаты: так платёж видит остальное приложение. */
public interface PaymentProcessor {

    /** Списать сумму (в копейках) со счёта. */
    PaymentResult pay(String accountId, long amountCents);
}
