package br.edu.ufcg.cuida.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.ufcg.cuida.dto.NotificationResponse;
import br.edu.ufcg.cuida.exception.UnauthorizedActionException;
import br.edu.ufcg.cuida.model.Notification;
import br.edu.ufcg.cuida.model.Report;
import br.edu.ufcg.cuida.model.ReportStatus;
import br.edu.ufcg.cuida.model.User;
import br.edu.ufcg.cuida.model.UserRole;
import br.edu.ufcg.cuida.repository.NotificationRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    private NotificationService notificationService;
    private User author;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationService(notificationRepository);
        author = new User("maria@estudante.ufcg.edu.br", "h", "Maria", "Maria", null, UserRole.USER);
        author.setId(1L);
    }

    @Test
    void shouldNotifyAndListNotificationsForAuthor() {
        final Report report = new Report();
        report.setId(5L);
        report.setTitle("Torneira quebrada");
        report.setAuthor(author);

        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));
        final Notification saved = notificationService.notifyStatusChange(
                report, ReportStatus.RESOLVIDO, "Torneira substituída.");

        assertEquals(5L, saved.getReportId());
        assertEquals(ReportStatus.RESOLVIDO, saved.getNewStatus());
        assertTrue(saved.getMessage().contains("Resolvido"));

        when(notificationRepository.findByRecipientIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(saved));
        when(notificationRepository.countByRecipientIdAndReadFalse(1L)).thenReturn(1L);
        final List<NotificationResponse> list = notificationService.listForUser(1L);
        assertEquals(1, list.size());
        assertEquals("Torneira substituída.", list.get(0).institutionalResponse());
        assertEquals(1L, notificationService.countUnread(1L));
    }

    @Test
    void shouldMarkAsReadOnlyForRecipientAndSupportMarkAllRead() {
        final Notification notification = new Notification(
                author, 5L, "Torneira quebrada", ReportStatus.EM_ANALISE, null, "msg");
        notification.setId(77L);

        when(notificationRepository.findById(77L)).thenReturn(Optional.of(notification));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

        when(notificationRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(br.edu.ufcg.cuida.exception.ResourceNotFoundException.class,
                () -> notificationService.markAsRead(999L, 1L));
        assertThrows(UnauthorizedActionException.class, () -> notificationService.markAsRead(77L, 999L));

        final NotificationResponse readResp = notificationService.markAsRead(77L, 1L);
        assertTrue(readResp.read());

        notification.setRead(false);
        when(notificationRepository.findByRecipientIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(notification));
        notificationService.markAllAsRead(1L);
        assertTrue(notification.isRead());
        verify(notificationRepository).saveAll(List.of(notification));

        notificationService.deleteByReportId(5L);
        verify(notificationRepository).deleteByReportId(5L);
    }
}
