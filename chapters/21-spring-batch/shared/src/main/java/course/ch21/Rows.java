package course.ch21;

import java.util.List;
import org.springframework.batch.item.support.AbstractItemCountingItemStreamItemReader;

/** Стабильный источник. Базовый класс хранит позицию в ExecutionContext. */
public final class Rows extends AbstractItemCountingItemStreamItemReader<String> {
    private final List<String> data;
    private int index;

    public Rows(List<String> data) {
        this.data = List.copyOf(data);
        setName("catalogRows");
    }

    protected void doOpen() { index = 0; }
    protected void doClose() {}
    protected String doRead() { return index < data.size() ? data.get(index++) : null; }
    protected void jumpToItem(int position) { index = position; }
}
