package course.ch06.notify;

import course.ch06.domain.Notifier;
import org.springframework.stereotype.Service;

/** Готовый код. Квитанция о выдаче книги. Ему подходит любой отправитель — каким его снабдят. */
@Service
public class ReceiptService {

    private final Notifier notifier;

    public ReceiptService(Notifier notifier) {
        this.notifier = notifier;
    }

    public void sendReceipt(String member, String title) {
        notifier.send(member, "Receipt: " + title);
    }
}
