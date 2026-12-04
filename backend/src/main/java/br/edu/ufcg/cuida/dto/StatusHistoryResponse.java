package br.edu.ufcg.cuida.dto;

import br.edu.ufcg.cuida.model.ReportStatus;
import br.edu.ufcg.cuida.model.ReportStatusHistory;
import java.time.LocalDateTime;

/**
 * Entrada do historico de alteracoes de situacao de um relato.
 */
public record StatusHistoryResponse(
        Long id,
        ReportStatus previousStatus,
        String previousStatusLabel,
        ReportStatus newStatus,
        String newStatusLabel,
        String institutionalResponse,
        LocalDateTime changedAt
) {

    public static StatusHistoryResponse from(final ReportStatusHistory entry) {
        return new StatusHistoryResponse(
                entry.getId(),
                entry.getPreviousStatus(),
                entry.getPreviousStatus().getLabel(),
                entry.getNewStatus(),
                entry.getNewStatus().getLabel(),
                entry.getInstitutionalResponse(),
                entry.getChangedAt()
        );
    }
}
