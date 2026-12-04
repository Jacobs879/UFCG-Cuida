package br.edu.ufcg.cuida.controller;

import br.edu.ufcg.cuida.dto.MetadataResponse;
import br.edu.ufcg.cuida.model.Campus;
import br.edu.ufcg.cuida.model.ReportCategory;
import br.edu.ufcg.cuida.model.ReportStatus;
import java.util.Arrays;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints de metadados (campi, categorias e situacoes) e healthcheck.
 */
@RestController
@RequestMapping("/api")
public class MetadataController {

    @GetMapping("/metadata")
    public ResponseEntity<MetadataResponse> metadata() {
        final List<MetadataResponse.CampusOption> campuses = Arrays.stream(Campus.values())
                .map(c -> new MetadataResponse.CampusOption(
                        c.name(), c.getLabel(), c.getLatitude(), c.getLongitude(), c.getDefaultZoom()))
                .toList();

        final List<MetadataResponse.OptionItem> categories = Arrays.stream(ReportCategory.values())
                .map(cat -> new MetadataResponse.OptionItem(cat.name(), cat.getLabel()))
                .toList();

        final List<MetadataResponse.StatusOption> statuses = Arrays.stream(ReportStatus.values())
                .map(st -> new MetadataResponse.StatusOption(st.name(), st.getLabel(), st.getColorHex()))
                .toList();

        return ResponseEntity.ok(new MetadataResponse(campuses, categories, statuses));
    }
}
