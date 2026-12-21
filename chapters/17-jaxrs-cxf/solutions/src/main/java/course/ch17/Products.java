package course.ch17;

import javax.ws.rs.*;
import javax.ws.rs.core.Response;
import javax.ws.rs.container.*;
import javax.ws.rs.ext.ExceptionMapper;
import java.net.URI;
import java.net.http.*;
import java.util.Map;

@Path("/products")
@Produces("application/json")
public class Products {
    public static class Input {
        public String code;
        public String name;
    }

    public static class Item {
        public final String code;
        public final String name;

        public Item(String code, String name) {
            this.code = code;
            this.name = name;
        }
    }

    public static class Invalid extends RuntimeException {
        public Invalid(String field) { super(field); }
    }

    public static class Errors implements ExceptionMapper<Invalid> {
        public Response toResponse(Invalid error) { return problem(error); }
    }

    public static class Trace implements ContainerResponseFilter {
        public void filter(ContainerRequestContext in, ContainerResponseContext out) {
            out.getHeaders().putSingle("X-Trace", trace(in.getHeaderString("X-Trace")));
        }
    }

    // ШАГ 1 · Идентификатор запроса ───────────────────────────
    /**
     * Верни очищенный от крайних пробелов идентификатор X-Trace. Если значения нет или оно пустое, верни local.
     * Пример — пробелы ⇒ local / r7 ⇒ r7.
     * Подсказка — Заголовок может отсутствовать.
     */
    public static String trace(String value) {
        return value == null || value.isBlank() ? "local" : value.strip();
    }

    // ШАГ 2 · Параметры GET ───────────────────────────
    /**
     * Верни JSON с полями code и copies. Число копий по умолчанию равно 1. Для числа меньше единицы выброси Invalid с полем copies.
     * Пример — GET /A?copies=2 ⇒ code=A, copies=2 / GET /B ⇒ copies=1.
     * Подсказка — Сравни имена параметров с шаблоном пути.
     */
    @GET @Path("/{code}")
    public Map<String, Object> get(@PathParam("code") String code,
        @DefaultValue("1") @QueryParam("copies") int copies) {
        if (copies < 1) throw new Invalid("copies");
        return Map.of("code", code, "copies", copies);
    }

    // ШАГ 3 · Входная модель и конвертер ───────────────────────────
    /**
     * Преобразуй Input в новый Item без крайних пробелов. Не меняй вход. При отсутствии тела или кода выброси Invalid(code), при пустом названии Invalid(name). Пробелы не считаются значением.
     * Пример — X и Milk ⇒ Item(X, Milk) / пустое имя ⇒ Invalid(name).
     * Подсказка — Проверяй поля в порядке code, name.
     */
    public static Item convert(Input input) {
        if (input == null || input.code == null || input.code.isBlank()) throw new Invalid("code");
        if (input.name == null || input.name.isBlank()) throw new Invalid("name");
        return new Item(input.code.strip(), input.name.strip());
    }

    // ШАГ 4 · Ответ POST ───────────────────────────
    /**
     * Верни 201 и преобразованную карточку товара. Сохранение в БД в этом уроке не требуется. Ошибку конвертации передай наружу.
     * Пример — валидный JSON ⇒ 201 и Item / пустой code ⇒ Invalid(code).
     * Подсказка — HTTP-статус и тело задаются отдельно.
     */
    @POST @Consumes("application/json")
    public Response create(Input input) {
        return Response.status(201).entity(convert(input)).build();
    }

    // ШАГ 5 · Ошибки полей ───────────────────────────
    /**
     * Преобразуй Invalid в ответ 400 c единственным JSON-полем field, содержащим имя проблемного параметра.
     * Пример — Invalid(code) ⇒ 400, field=code / Invalid(copies) ⇒ 400, field=copies.
     * Подсказка — Имя поля уже хранится в исключении.
     */
    public static Response problem(Invalid error) {
        return Response.status(400).entity(Map.of("field", error.getMessage())).build();
    }
}
