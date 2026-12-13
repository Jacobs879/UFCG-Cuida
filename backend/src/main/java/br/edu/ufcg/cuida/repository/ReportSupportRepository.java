package br.edu.ufcg.cuida.repository;

import br.edu.ufcg.cuida.model.ReportSupport;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repositorio JPA para votos de apoio ("Eu tambem") em relatos.
 */
public interface ReportSupportRepository extends JpaRepository<ReportSupport, Long> {

    Optional<ReportSupport> findByReportIdAndUserId(Long reportId, Long userId);

    boolean existsByReportIdAndUserId(Long reportId, Long userId);

    @Query("SELECT rs.report.id FROM ReportSupport rs WHERE rs.user.id = :userId")
    List<Long> findSupportedReportIdsByUserId(@Param("userId") Long userId);

    void deleteByReportId(Long reportId);
}
