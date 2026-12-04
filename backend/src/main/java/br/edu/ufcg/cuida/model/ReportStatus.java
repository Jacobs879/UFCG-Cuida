package br.edu.ufcg.cuida.model;

/**
 * Situacoes possiveis de um relato no fluxo de triagem (RF-08).
 */
public enum ReportStatus {
    RECEBIDO("Recebido", "#2563EB"),
    EM_ANALISE("Em análise", "#D97706"),
    ENCAMINHADO("Encaminhado", "#7C3AED"),
    RESOLVIDO("Resolvido", "#16A34A"),
    REJEITADO("Rejeitado", "#DC2626");

    private final String label;
    private final String colorHex;

    ReportStatus(final String label, final String colorHex) {
        this.label = label;
        this.colorHex = colorHex;
    }

    public String getLabel() {
        return label;
    }

    public String getColorHex() {
        return colorHex;
    }
}
