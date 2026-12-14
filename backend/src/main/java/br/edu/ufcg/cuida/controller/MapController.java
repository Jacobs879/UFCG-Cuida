package br.edu.ufcg.cuida.controller;

import br.edu.ufcg.cuida.dto.ReportResponse;
import br.edu.ufcg.cuida.model.Campus;
import br.edu.ufcg.cuida.model.ReportCategory;
import br.edu.ufcg.cuida.model.ReportStatus;
import br.edu.ufcg.cuida.security.AuthenticatedUser;
import br.edu.ufcg.cuida.service.MapProxyService;
import br.edu.ufcg.cuida.service.ReportService;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints que expoem o mapa interativo gerado via Python Folium (RNF/PROC-02).
 */
@RestController
@RequestMapping("/api/map")
public class MapController {

    private final ReportService reportService;
    private final MapProxyService mapProxyService;

    public MapController(final ReportService reportService, final MapProxyService mapProxyService) {
        this.reportService = reportService;
        this.mapProxyService = mapProxyService;
    }

    @GetMapping(value = "/picker", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> renderPickerMap(
            @RequestParam(required = false) final Campus campus,
            @RequestParam(required = false) final Double lat,
            @RequestParam(required = false) final Double lng
    ) {
        final String html = mapProxyService.renderPickerMap(campus, lat, lng);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(html);
    }

    @GetMapping(value = "/reports", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> renderReportsMap(
            @RequestParam(required = false) final Campus campus,
            @RequestParam(required = false) final ReportCategory category,
            @RequestParam(required = false) final ReportStatus status,
            @RequestParam(required = false) final Double focusLat,
            @RequestParam(required = false) final Double focusLng,
            @AuthenticationPrincipal final AuthenticatedUser principal
    ) {
        final List<ReportResponse> filtered = reportService.listReports(
                campus, category, status, "recent", principal.id());
        final String html = mapProxyService.renderReportsMap(campus, filtered, focusLat, focusLng);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(html);
    }
}
