package br.edu.ufcg.cuida.dto;

import java.util.List;

/**
 * Metadados de dominios (campi, categorias e situacoes) expostos ao frontend.
 */
public record MetadataResponse(
        List<CampusOption> campuses,
        List<OptionItem> categories,
        List<StatusOption> statuses
) {

    public record CampusOption(
            String value,
            String label,
            double latitude,
            double longitude,
            int defaultZoom
    ) {
    }

    public record OptionItem(
            String value,
            String label
    ) {
    }

    public record StatusOption(
            String value,
            String label,
            String colorHex
    ) {
    }
}
