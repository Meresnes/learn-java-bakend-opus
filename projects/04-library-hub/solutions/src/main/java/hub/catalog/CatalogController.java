package hub.catalog;

import hub.catalog.CatalogService.ImportResult;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalog")
public class CatalogController {

    private final CatalogService service;

    public CatalogController(CatalogService service) {
        this.service = service;
    }

    @GetMapping(value = "/export", produces = MediaType.APPLICATION_XML_VALUE)
    public CatalogXml export() {
        return service.export();
    }

    @PostMapping(value = "/import", consumes = MediaType.APPLICATION_XML_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ImportResult importCatalog(@RequestBody CatalogXml catalog) {
        return service.importCatalog(catalog);
    }
}
