package course.ch09;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import course.ch09.layers.api.CreateOrderRequest;
import course.ch09.layers.api.LineRequest;
import course.ch09.layers.api.OrderResponse;
import course.ch09.layers.repository.InMemoryOrderRepository;
import course.ch09.layers.service.OrderService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Проверки урока 1. Этот файл менять не нужно. */
@DisplayName("Урок 1")
class LayersTest {

    /** Скомпилированные классы пакета layers — ArchUnit проверяет, кто от кого зависит. */
    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("course.ch09.layers");

    private static CreateOrderRequest request(String customer, LineRequest... lines) {
        return new CreateOrderRequest(customer, List.of(lines));
    }

    @Test
    @DisplayName("Шаг 1 · placeOrder считает суммы и скидку, getOrder находит заказ")
    void step01_service() {
        OrderService service = new OrderService(new InMemoryOrderRepository());

        OrderResponse small = service.placeOrder(request(" Ann ", new LineRequest("DUNE", 2, 1500), new LineRequest("PEN", 1, 300)));
        assertThat(small).isEqualTo(new OrderResponse(1, "Ann", 3300, 0, 3300, "NEW"));

        OrderResponse big = service.placeOrder(request("Bob", new LineRequest("CLEAN-CODE", 3, 3500)));
        assertThat(big).as("от 100 рублей — скидка 10%")
                .isEqualTo(new OrderResponse(2, "Bob", 10500, 1050, 9450, "NEW"));
        OrderResponse exactly = service.placeOrder(request("Kate", new LineRequest("BOOK", 1, 10000)));
        assertThat(exactly.discountCents()).as("ровно 100 рублей — скидка есть").isEqualTo(1000);

        assertThat(service.getOrder(2)).isEqualTo(big);
        assertThatThrownBy(() -> service.getOrder(99)).isInstanceOf(NoSuchElementException.class);
    }

    @Test
    @DisplayName("Шаг 1 · placeOrder отвергает неправильные заказы")
    void step01_validation() {
        OrderService service = new OrderService(new InMemoryOrderRepository());
        assertThatThrownBy(() -> service.placeOrder(request("  ", new LineRequest("A", 1, 100))))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.placeOrder(request("Ann")))
                .as("заказ без строк").isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.placeOrder(request("Ann", new LineRequest("A", 0, 100))))
                .as("количество должно быть положительным").isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.placeOrder(request("Ann", new LineRequest("A", 1, -5))))
                .as("цена не может быть отрицательной").isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.getOrder(1)).as("ни один заказ не сохранился").isInstanceOf(NoSuchElementException.class);

        noClasses().that().resideInAPackage("..service..")
                .should().dependOnClassesThat().resideInAPackage("..web..")
                .because("сервис не должен знать о слое web")
                .check(CLASSES);
    }

    @Test
    @DisplayName("Шаг 2 · контроллер не обращается к хранилищу напрямую")
    void step02_controllerUsesService() {
        noClasses().that().resideInAPackage("..web..")
                .should().dependOnClassesThat().resideInAPackage("..repository..")
                .because("контроллер работает только через сервис")
                .check(CLASSES);
    }

    @Test
    @DisplayName("Шаг 2 · контроллер не отдаёт наружу объекты предметной области")
    void step02_controllerReturnsDto() {
        noClasses().that().resideInAPackage("..web..")
                .should().dependOnClassesThat().resideInAPackage("..domain..")
                .because("наружу уходят только DTO из пакета api")
                .check(CLASSES);
    }

    @Test
    @DisplayName("Шаг 3 · предметная область ни от кого не зависит")
    void step03_domainIsIndependent() {
        noClasses().that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAnyPackage("..api..", "..web..", "..service..", "..repository..")
                .because("предметная область — центр приложения, остальные слои зависят от неё, а не наоборот")
                .check(CLASSES);
    }
}
