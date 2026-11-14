package project03.reference;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Справочники: бренды и категории. */
@Service
@Transactional(readOnly = true)
public class ReferenceService {

    private final BrandRepository brands;
    private final CategoryRepository categories;

    public ReferenceService(BrandRepository brands, CategoryRepository categories) {
        this.brands = brands;
        this.categories = categories;
    }

    public List<BrandResponse> brands() {
        return brands.findAll(Sort.by("name")).stream()
                .map(brand -> new BrandResponse(brand.getId(), brand.getName()))
                .toList();
    }

    public List<CategoryResponse> categories() {
        return categories.findAll(Sort.by("name")).stream()
                .map(category -> new CategoryResponse(category.getId(), category.getCode(), category.getName()))
                .toList();
    }
}
