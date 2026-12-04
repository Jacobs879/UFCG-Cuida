package br.edu.ufcg.cuida.dto;

import br.edu.ufcg.cuida.model.ReportStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Payload de atualizacao de situacao pela equipe de triagem (RF-08).
 */
public record UpdateStatusRequest(
        @NotNull(message = "Selecione a nova situação do relato.")
        ReportStatus status,

        @Size(max = 1000, message = "A resposta institucional deve ter no máximo 1000 caracteres.")
        String institutionalResponse
) {
}
