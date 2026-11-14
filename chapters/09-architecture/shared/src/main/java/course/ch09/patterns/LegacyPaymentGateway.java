package course.ch09.patterns;

/**
 * Готовый код. Старая платёжная библиотека стороннего банка. Менять её нельзя.
 *
 * <p>Её API неудобен: сумма в рублях дробным числом, результат — числовой код:
 * <ul>
 *   <li>{@code 0}  — платёж прошёл;</li>
 *   <li>{@code 51} — недостаточно средств;</li>
 *   <li>{@code 14} — неверный номер счёта;</li>
 *   <li>любой другой код — техническая ошибка банка.</li>
 * </ul>
 *
 * <p>Учебная имитация: результат зависит от номера счёта, а последний вызов запоминается.
 */
public class LegacyPaymentGateway {

    private int calls;
    private String lastAccount;
    private double lastAmountRub;

    public int makePayment(String accountNumber, double amountRub) {
        calls++;
        lastAccount = accountNumber;
        lastAmountRub = amountRub;
        if (accountNumber == null || !accountNumber.startsWith("ACC-")) {
            return 14;
        }
        return switch (accountNumber) {
            case "ACC-EMPTY" -> 51;
            case "ACC-BROKEN" -> 96;
            default -> 0;
        };
    }

    public int calls() { return calls; }
    public String lastAccount() { return lastAccount; }
    public double lastAmountRub() { return lastAmountRub; }
}
