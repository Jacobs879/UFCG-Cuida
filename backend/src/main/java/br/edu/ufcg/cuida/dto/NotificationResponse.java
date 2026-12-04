package br.edu.ufcg.cuida.dto;

import br.edu.ufcg.cuida.model.Notification;
import br.edu.ufcg.cuida.model.ReportStatus;
import java.time.LocalDateTime;

/**
 * Notificacao de mudanca de situacao exibida ao autor do relato (RF-10).
 */
public record NotificationResponse(
        Long id,
        Long reportId,
        String reportTitle,
        ReportStatus newStatus,
        String newStatusLabel,
        String institutionalResponse,
        String message,
        boolean read,
        LocalDateTime createdAt
) {

    public static NotificationResponse from(final Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getReportId(),
                notification.getReportTitle(),
                notification.getNewStatus(),
                notification.getNewStatus().getLabel(),
                notification.getInstitutionalResponse(),
                notification.getMessage(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }
}
