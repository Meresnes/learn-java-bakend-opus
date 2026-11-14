package course.ch09.patterns;

/** Готовый код. Правило скидки: по цене в копейках возвращает цену со скидкой. */
public interface DiscountStrategy {

    long apply(long priceCents);
}
