package course.ch09.patterns;

/** ЭТАЛОН к уроку 3, шаг 5. Адаптер: наш интерфейс снаружи, старая библиотека внутри. */
public class LegacyPaymentAdapter implements PaymentProcessor {

    private final LegacyPaymentGateway gateway;

    public LegacyPaymentAdapter(LegacyPaymentGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public PaymentResult pay(String accountId, long amountCents) {
        if (amountCents <= 0) {
            throw new IllegalArgumentException("Amount must be positive: " + amountCents);
        }
        int code = gateway.makePayment(accountId, amountCents / 100.0);
        return switch (code) {
            case 0 -> PaymentResult.APPROVED;
            case 51 -> PaymentResult.DECLINED_INSUFFICIENT_FUNDS;
            case 14 -> PaymentResult.DECLINED_INVALID_ACCOUNT;
            default -> PaymentResult.ERROR;
        };
    }
}
