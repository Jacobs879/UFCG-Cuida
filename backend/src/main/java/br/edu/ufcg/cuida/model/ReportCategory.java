package br.edu.ufcg.cuida.model;

/**
 * Categorias de problemas de infraestrutura definidas no RF-02.
 */
public enum ReportCategory {
    BANHEIROS_HIGIENE("Banheiros e higiene"),
    ILUMINACAO("Iluminação"),
    AGUA_INSTALACOES("Água e instalações"),
    EQUIPAMENTOS("Equipamentos"),
    ACESSIBILIDADE("Acessibilidade"),
    ESTRUTURA_MOBILIARIO("Estrutura e mobiliário");

    private final String label;

    ReportCategory(final String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
