package br.edu.ufcg.cuida.model;

/**
 * Perfis de acesso suportados pelo UFCG Cuida.
 */
public enum UserRole {
    USER("Usuário"),
    TRIAGE("Equipe de triagem");

    private final String label;

    UserRole(final String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
