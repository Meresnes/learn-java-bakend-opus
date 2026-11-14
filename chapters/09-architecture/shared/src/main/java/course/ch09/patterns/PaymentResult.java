package course.ch09.patterns;

/** Готовый код. Итог оплаты в понятиях нашего приложения. */
public enum PaymentResult {
    APPROVED,
    DECLINED_INSUFFICIENT_FUNDS,
    DECLINED_INVALID_ACCOUNT,
    ERROR
}
