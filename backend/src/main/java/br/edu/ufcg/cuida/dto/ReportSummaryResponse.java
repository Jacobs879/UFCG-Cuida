package br.edu.ufcg.cuida.dto;

import br.edu.ufcg.cuida.model.ReportStatus;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Resumo numerico agregado dos relatos por situacao, sem qualquer dado pessoal.
 */
public record ReportSummaryResponse(
        long total,
        long recebido,
        long emAnalise,
        long encaminhado,
        long resolvido,
        long rejeitado
) {

    /**
     * Projecao da contagem de relatos agrupada por situacao.
     */
    public interface StatusCount {
        ReportStatus getStatus();

        Long getTotal();
    }

    /**
     * Monta o resumo a partir das contagens agrupadas, tratando situacoes ausentes como zero.
     */
    public static ReportSummaryResponse fromCounts(final List<? extends StatusCount> rows) {
        final Map<ReportStatus, Long> counts = new EnumMap<>(ReportStatus.class);
        for (final StatusCount row : rows) {
            if (row.getStatus() != null && row.getTotal() != null) {
                counts.merge(row.getStatus(), row.getTotal(), Long::sum);
            }
        }
        final long total = counts.values().stream().mapToLong(Long::longValue).sum();
        return new ReportSummaryResponse(
                total,
                counts.getOrDefault(ReportStatus.RECEBIDO, 0L),
                counts.getOrDefault(ReportStatus.EM_ANALISE, 0L),
                counts.getOrDefault(ReportStatus.ENCAMINHADO, 0L),
                counts.getOrDefault(ReportStatus.RESOLVIDO, 0L),
                counts.getOrDefault(ReportStatus.REJEITADO, 0L)
        );
    }
}
