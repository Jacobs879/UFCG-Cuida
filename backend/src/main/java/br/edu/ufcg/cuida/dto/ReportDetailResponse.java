package br.edu.ufcg.cuida.dto;

import java.util.List;

/**
 * Detalhes completos de um relato, incluindo seu historico de situacoes (RF-07, RF-08).
 */
public record ReportDetailResponse(
        ReportResponse report,
        List<StatusHistoryResponse> history
) {
}
