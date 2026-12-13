package br.edu.ufcg.cuida.service;

import br.edu.ufcg.cuida.dto.NotificationResponse;
import br.edu.ufcg.cuida.exception.ResourceNotFoundException;
import br.edu.ufcg.cuida.exception.UnauthorizedActionException;
import br.edu.ufcg.cuida.model.Notification;
import br.edu.ufcg.cuida.model.Report;
import br.edu.ufcg.cuida.model.ReportStatus;
import br.edu.ufcg.cuida.repository.NotificationRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servico responsavel pelo registro e leitura de notificacoes ao autor (RF-10).
 */
@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(final NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public Notification notifyStatusChange(final Report report, final ReportStatus newStatus,
            final String institutionalResponse) {
        final String message = "Seu relato \"" + report.getTitle()
                + "\" mudou para a situação: " + newStatus.getLabel() + ".";
        final Notification notification = new Notification(
                report.getAuthor(),
                report.getId(),
                report.getTitle(),
                newStatus,
                institutionalResponse,
                message
        );
        return notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> listForUser(final Long userId) {
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(NotificationResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public long countUnread(final Long userId) {
        return notificationRepository.countByRecipientIdAndReadFalse(userId);
    }

    @Transactional
    public NotificationResponse markAsRead(final Long notificationId, final Long userId) {
        final Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notificação não encontrada."));

        if (!notification.getRecipient().getId().equals(userId)) {
            throw new UnauthorizedActionException("Você não tem permissão para alterar esta notificação.");
        }
        notification.setRead(true);
        return NotificationResponse.from(notificationRepository.save(notification));
    }

    @Transactional
    public void markAllAsRead(final Long userId) {
        final List<Notification> notifications = notificationRepository.findByRecipientIdOrderByCreatedAtDesc(userId);
        for (final Notification notification : notifications) {
            if (!notification.isRead()) {
                notification.setRead(true);
            }
        }
        notificationRepository.saveAll(notifications);
    }

    @Transactional
    public void deleteByReportId(final Long reportId) {
        notificationRepository.deleteByReportId(reportId);
    }
}
