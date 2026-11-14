package project03.exchange;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import project03.product.Product;
import project03.product.ProductRepository;
import project03.reference.Brand;
import project03.reference.BrandRepository;
import project03.reference.Category;
import project03.reference.CategoryRepository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Выгрузка и загрузка каталога в XML. */
@Service
public class CatalogExchangeService {

    private static final Pattern SKU = Pattern.compile("[A-Z]{2}-[0-9]{4}");

    private final ProductRepository products;
    private final BrandRepository brands;
    private final CategoryRepository categories;

    public CatalogExchangeService(ProductRepository products, BrandRepository brands, CategoryRepository categories) {
        this.products = products;
        this.brands = brands;
        this.categories = categories;
    }

    @Transactional(readOnly = true)
    public CatalogXml exportCatalog() {
        return new CatalogXml(products.findAllByOrderBySku().stream()
                .map(p -> new ProductXml(p.getSku(), p.getName(), p.getDescription(),
                        p.getBrand().getName(), p.getCategory().getCode(), p.getPriceCents(), p.getStock()))
                .toList());
    }

    /** Весь файл в одной транзакции: либо загружается целиком, либо не загружается вовсе. */
    @Transactional
    public ImportResult importCatalog(CatalogXml catalog) {
        List<ProductXml> records = catalog.getProducts();
        Map<String, Brand> brandsByName = brands.findAll().stream()
                .collect(Collectors.toMap(Brand::getName, Function.identity()));
        Map<String, Category> categoriesByCode = categories.findAll().stream()
                .collect(Collectors.toMap(Category::getCode, Function.identity()));

        // 1. Проверяем все записи, ничего не меняя в базе.
        List<String> errors = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < records.size(); i++) {
            ProductXml record = records.get(i);
            List<String> problems = problems(record, seen, brandsByName, categoriesByCode);
            if (!problems.isEmpty()) {
                String key = record.getSku() == null ? "#" + (i + 1) : record.getSku();
                errors.add("Product " + key + ": " + String.join(", ", problems));
            }
        }
        if (!errors.isEmpty()) {
            throw new ImportRejectedException(errors);
        }

        // 2. Применяем: один запрос за всеми существующими товарами файла, а не по запросу на запись.
        Map<String, Product> existing = products.findBySkuIn(records.stream().map(ProductXml::getSku).toList())
                .stream().collect(Collectors.toMap(Product::getSku, Function.identity()));
        int created = 0;
        int updated = 0;
        for (ProductXml record : records) {
            Brand brand = brandsByName.get(record.getBrand());
            Category category = categoriesByCode.get(record.getCategory());
            Product product = existing.get(record.getSku());
            if (product == null) {
                products.save(new Product(record.getSku(), record.getName(), record.getDescription(),
                        brand, category, record.getPriceCents(), record.getStock()));
                created++;
            } else if (differs(product, record, brand, category)) {
                product.setName(record.getName());
                product.setDescription(record.getDescription());
                product.setBrand(brand);
                product.setCategory(category);
                product.setPriceCents(record.getPriceCents());
                product.setStock(record.getStock());
                updated++;
            }
        }
        return new ImportResult(created, updated);
    }

    private static List<String> problems(ProductXml record, Set<String> seen,
                                         Map<String, Brand> brands, Map<String, Category> categories) {
        List<String> problems = new ArrayList<>();
        if (record.getSku() == null || !SKU.matcher(record.getSku()).matches()) {
            problems.add("invalid SKU");
        } else if (!seen.add(record.getSku())) {
            problems.add("duplicate SKU in file");
        }
        if (record.getName() == null || record.getName().isBlank()) {
            problems.add("name is required");
        }
        if (!brands.containsKey(record.getBrand())) {
            problems.add("unknown brand " + record.getBrand());
        }
        if (!categories.containsKey(record.getCategory())) {
            problems.add("unknown category " + record.getCategory());
        }
        if (record.getPriceCents() == null || record.getPriceCents() < 0) {
            problems.add("price must be zero or positive");
        }
        if (record.getStock() == null || record.getStock() < 0) {
            problems.add("stock must be zero or positive");
        }
        return problems;
    }

    private static boolean differs(Product product, ProductXml record, Brand brand, Category category) {
        return !Objects.equals(product.getName(), record.getName())
                || !Objects.equals(product.getDescription(), record.getDescription())
                || !Objects.equals(product.getBrand().getId(), brand.getId())
                || !Objects.equals(product.getCategory().getId(), category.getId())
                || product.getPriceCents() != record.getPriceCents()
                || product.getStock() != record.getStock();
    }
}
