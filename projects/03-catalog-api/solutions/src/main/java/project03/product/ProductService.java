package project03.product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import project03.common.BadRequestException;
import project03.common.ConflictException;
import project03.common.NotFoundException;
import project03.common.PageResponse;
import project03.reference.Brand;
import project03.reference.BrandRepository;
import project03.reference.Category;
import project03.reference.CategoryRepository;

import java.util.Locale;
import java.util.Set;

/** Бизнес-логика товаров. */
@Service
@Transactional(readOnly = true)
public class ProductService {

    private static final Set<String> SORTABLE = Set.of("name", "sku", "priceCents", "stock");

    private final ProductRepository products;
    private final BrandRepository brands;
    private final CategoryRepository categories;

    public ProductService(ProductRepository products, BrandRepository brands, CategoryRepository categories) {
        this.products = products;
        this.brands = brands;
        this.categories = categories;
    }

    public ProductResponse get(long id) {
        return products.findWithRefsById(id)
                .map(ProductMapper::toResponse)
                .orElseThrow(() -> notFound(id));
    }

    public PageResponse<ProductResponse> search(ProductFilter filter, Pageable pageable) {
        Sort sort = pageable.getSort().isSorted() ? pageable.getSort() : Sort.by("name");
        for (Sort.Order order : sort) {
            if (!SORTABLE.contains(order.getProperty())) {
                throw new BadRequestException("Cannot sort by '" + order.getProperty() + "', allowed: " + SORTABLE);
            }
        }
        // id в конце — чтобы порядок был однозначным даже при одинаковых значениях.
        Pageable page = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort.and(Sort.by("id")));

        Page<Product> result = products.search(pattern(filter.q()), blankToNull(filter.category()), page);
        return new PageResponse<>(
                result.getContent().stream().map(ProductMapper::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages());
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        if (products.existsBySku(request.sku())) {
            throw duplicateSku(request.sku());
        }
        Product product = new Product(request.sku(), request.name(), request.description(),
                brand(request.brandId()), category(request.categoryId()),
                request.priceCents(), request.stock());
        return ProductMapper.toResponse(products.save(product));
    }

    @Transactional
    public ProductResponse update(long id, ProductRequest request) {
        Product product = products.findById(id).orElseThrow(() -> notFound(id));
        if (!product.getSku().equals(request.sku()) && products.existsBySku(request.sku())) {
            throw duplicateSku(request.sku());
        }
        product.setSku(request.sku());
        product.setName(request.name());
        product.setDescription(request.description());
        product.setBrand(brand(request.brandId()));
        product.setCategory(category(request.categoryId()));
        product.setPriceCents(request.priceCents());
        product.setStock(request.stock());
        return ProductMapper.toResponse(product);       // сохранит dirty checking при завершении транзакции
    }

    @Transactional
    public void delete(long id) {
        if (!products.existsById(id)) {
            throw notFound(id);
        }
        products.deleteById(id);
    }

    private Brand brand(long id) {
        return brands.findById(id).orElseThrow(() -> new BadRequestException("Brand " + id + " not found"));
    }

    private Category category(long id) {
        return categories.findById(id).orElseThrow(() -> new BadRequestException("Category " + id + " not found"));
    }

    private static String pattern(String q) {
        if (q == null || q.isBlank()) {
            return "%";
        }
        String escaped = q.strip().toLowerCase(Locale.ROOT).replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + escaped + "%";
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    private static NotFoundException notFound(long id) {
        return new NotFoundException("Product " + id + " not found");
    }

    private static ConflictException duplicateSku(String sku) {
        return new ConflictException("Product with SKU " + sku + " already exists");
    }
}
