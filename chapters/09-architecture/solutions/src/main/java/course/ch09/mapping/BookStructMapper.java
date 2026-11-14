package course.ch09.mapping;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.math.BigDecimal;
import java.util.List;

/**
 * ЭТАЛОН к уроку 2, шаги 2–3. Маппер MapStruct: реализацию генерирует процессор аннотаций при компиляции.
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface BookStructMapper {

    // ШАГ 2
    @Mapping(target = "authorName", source = "author.name")
    @Mapping(target = "price", source = "priceCents", qualifiedByName = "rubles")
    BookResponse toResponse(Book book);

    List<BookResponse> toResponses(List<Book> books);

    @Named("rubles")
    default String rubles(long cents) {
        return BigDecimal.valueOf(cents, 2).toPlainString();
    }

    // ШАГ 3
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "internalNote", ignore = true)
    void applyPatch(BookPatch patch, @MappingTarget Book book);
}
