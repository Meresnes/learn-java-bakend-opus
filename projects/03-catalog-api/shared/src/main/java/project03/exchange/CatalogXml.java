package project03.exchange;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Готовый код. Файл обмена каталогом:
 *
 * <pre>{@code
 * <catalog>
 *   <product sku="AU-1001">
 *     <name>Acme Buds</name>
 *     <description>Wireless earbuds</description>
 *     <brand>Acme</brand>
 *     <category>AUDIO</category>
 *     <priceCents>990000</priceCents>
 *     <stock>30</stock>
 *   </product>
 *   ...
 * </catalog>
 * }</pre>
 */
@JacksonXmlRootElement(localName = "catalog")
public class CatalogXml {

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "product")
    private List<ProductXml> products = new ArrayList<>();

    public CatalogXml() {
    }

    public CatalogXml(List<ProductXml> products) {
        this.products = new ArrayList<>(products);
    }

    public List<ProductXml> getProducts() { return products; }
    public void setProducts(List<ProductXml> products) { this.products = products == null ? new ArrayList<>() : products; }

    @Override
    public boolean equals(Object o) {
        return o instanceof CatalogXml other && Objects.equals(products, other.products);
    }

    @Override
    public int hashCode() {
        return Objects.hash(products);
    }
}
