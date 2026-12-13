package br.edu.ufcg.cuida.repository;

import br.edu.ufcg.cuida.model.ReportStatusHistory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio JPA para historico de situacoes de relatos.
 */
public interface ReportStatusHistoryRepository extends JpaRepository<ReportStatusHistory, Long> {

    List<ReportStatusHistory> findByReportIdOrderByChangedAtAsc(Long reportId);

    void deleteByReportId(Long reportId);
}
