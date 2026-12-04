package br.edu.ufcg.cuida.controller;

import br.edu.ufcg.cuida.dto.NotificationResponse;
import br.edu.ufcg.cuida.security.AuthenticatedUser;
import br.edu.ufcg.cuida.service.NotificationService;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints REST para consulta e leitura de notificacoes (RF-10).
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(final NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> list(
            @AuthenticationPrincipal final AuthenticatedUser principal
    ) {
        return ResponseEntity.ok(notificationService.listForUser(principal.id()));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> unreadCount(
            @AuthenticationPrincipal final AuthenticatedUser principal
    ) {
        return ResponseEntity.ok(Map.of("count", notificationService.countUnread(principal.id())));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<NotificationResponse> markAsRead(
            @PathVariable final Long id,
            @AuthenticationPrincipal final AuthenticatedUser principal
    ) {
        return ResponseEntity.ok(notificationService.markAsRead(id, principal.id()));
    }

    @PatchMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(@AuthenticationPrincipal final AuthenticatedUser principal) {
        notificationService.markAllAsRead(principal.id());
        return ResponseEntity.noContent().build();
    }
}
