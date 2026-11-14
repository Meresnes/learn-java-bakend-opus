package project03.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** Данные товара в запросах POST и PUT. */
public record ProductRequest(
        @NotBlank
        @Pattern(regexp = "^[A-Z]{2}-[0-9]{4}$", message = "must look like AB-1234")
        String sku,

        @NotBlank
        @Size(max = 200)
        String name,

        @Size(max = 2000)
        String description,

        @NotNull
        Long brandId,

        @NotNull
        Long categoryId,

        @NotNull
        @PositiveOrZero
        Long priceCents,

        @NotNull
        @PositiveOrZero
        Integer stock) {
}
