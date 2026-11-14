package hub.report;

import hub.report.ReportService.OverdueLoan;
import hub.report.ReportService.TopBook;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@Validated
public class ReportController {

    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }

    @GetMapping("/top-books")
    public List<TopBook> topBooks(@RequestParam(defaultValue = "5") @Min(1) @Max(50) int limit) {
        return service.topBooks(limit);
    }

    @GetMapping("/overdue")
    public List<OverdueLoan> overdue() {
        return service.overdue();
    }
}
