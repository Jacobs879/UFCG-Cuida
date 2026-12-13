package br.edu.ufcg.cuida.repository;

import br.edu.ufcg.cuida.model.Notification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio JPA para notificacoes dos autores de relatos (RF-10).
 */
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByRecipientIdOrderByCreatedAtDesc(Long recipientId);

    long countByRecipientIdAndReadFalse(Long recipientId);

    void deleteByReportId(Long reportId);
}
