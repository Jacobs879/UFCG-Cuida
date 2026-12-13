package br.edu.ufcg.cuida.controller;

import br.edu.ufcg.cuida.dto.CreateReportRequest;
import br.edu.ufcg.cuida.dto.ReportDetailResponse;
import br.edu.ufcg.cuida.dto.ReportResponse;
import br.edu.ufcg.cuida.dto.ReportSummaryResponse;
import br.edu.ufcg.cuida.dto.SupportToggleResponse;
import br.edu.ufcg.cuida.dto.UpdateStatusRequest;
import br.edu.ufcg.cuida.model.Campus;
import br.edu.ufcg.cuida.model.ReportCategory;
import br.edu.ufcg.cuida.model.ReportStatus;
import br.edu.ufcg.cuida.security.AuthenticatedUser;
import br.edu.ufcg.cuida.service.ReportService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints REST para criacao, listagem, triagem e apoio a relatos (RF-02 a RF-12).
 */
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(final ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping
    public ResponseEntity<ReportResponse> create(
            @Valid @RequestBody final CreateReportRequest request,
            @AuthenticationPrincipal final AuthenticatedUser principal
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reportService.createReport(request, principal.id()));
    }

    @GetMapping
    public ResponseEntity<List<ReportResponse>> list(
            @RequestParam(required = false) final Campus campus,
            @RequestParam(required = false) final ReportCategory category,
            @RequestParam(required = false) final ReportStatus status,
            @RequestParam(defaultValue = "recent") final String sortBy,
            @AuthenticationPrincipal final AuthenticatedUser principal
    ) {
        return ResponseEntity.ok(reportService.listReports(campus, category, status, sortBy, principal.id()));
    }

    @GetMapping("/summary")
    public ResponseEntity<ReportSummaryResponse> summary(
            @RequestParam(required = false) final Campus campus
    ) {
        return ResponseEntity.ok(reportService.getSummary(campus));
    }

    @GetMapping("/similar")
    public ResponseEntity<List<ReportResponse>> similar(
            @RequestParam final Campus campus,
            @RequestParam final ReportCategory category,
            @RequestParam final double lat,
            @RequestParam final double lng,
            @AuthenticationPrincipal final AuthenticatedUser principal
    ) {
        return ResponseEntity.ok(
                reportService.findSimilarReports(campus, category, lat, lng, principal.id()));
    }

    @GetMapping("/mine")
    public ResponseEntity<List<ReportResponse>> myReports(
            @AuthenticationPrincipal final AuthenticatedUser principal
    ) {
        return ResponseEntity.ok(reportService.listMyReports(principal.id()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReportDetailResponse> detail(
            @PathVariable final Long id,
            @AuthenticationPrincipal final AuthenticatedUser principal
    ) {
        return ResponseEntity.ok(reportService.getReportDetail(id, principal.id()));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('TRIAGE')")
    public ResponseEntity<ReportDetailResponse> updateStatus(
            @PathVariable final Long id,
            @Valid @RequestBody final UpdateStatusRequest request,
            @AuthenticationPrincipal final AuthenticatedUser principal
    ) {
        return ResponseEntity.ok(reportService.updateStatus(id, request, principal));
    }

    @PostMapping("/{id}/support")
    public ResponseEntity<SupportToggleResponse> toggleSupport(
            @PathVariable final Long id,
            @AuthenticationPrincipal final AuthenticatedUser principal
    ) {
        return ResponseEntity.ok(reportService.toggleSupport(id, principal.id()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable final Long id,
            @AuthenticationPrincipal final AuthenticatedUser principal
    ) {
        reportService.deleteReport(id, principal);
        return ResponseEntity.noContent().build();
    }
}
