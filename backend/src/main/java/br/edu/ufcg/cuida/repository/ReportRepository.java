package br.edu.ufcg.cuida.repository;

import br.edu.ufcg.cuida.dto.ReportSummaryResponse;
import br.edu.ufcg.cuida.model.Campus;
import br.edu.ufcg.cuida.model.Report;
import br.edu.ufcg.cuida.model.ReportCategory;
import br.edu.ufcg.cuida.model.ReportStatus;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repositorio JPA para relatos de infraestrutura.
 */
public interface ReportRepository extends JpaRepository<Report, Long> {

    @Query("""
            SELECT r FROM Report r
            JOIN FETCH r.author
            WHERE (:campus IS NULL OR r.campus = :campus)
              AND (:category IS NULL OR r.category = :category)
              AND (:status IS NULL OR r.status = :status)
            """)
    List<Report> findByFilters(
            @Param("campus") Campus campus,
            @Param("category") ReportCategory category,
            @Param("status") ReportStatus status,
            Sort sort
    );

    @Query("""
            SELECT r FROM Report r
            JOIN FETCH r.author
            WHERE r.author.id = :authorId
            ORDER BY r.createdAt DESC
            """)
    List<Report> findAllByAuthorIdOrderByCreatedAtDesc(@Param("authorId") Long authorId);

    @Query("""
            SELECT r.status AS status, COUNT(r) AS total FROM Report r
            WHERE (:campus IS NULL OR r.campus = :campus)
            GROUP BY r.status
            """)
    List<ReportSummaryResponse.StatusCount> countGroupedByStatus(@Param("campus") Campus campus);

    List<Report> findByCampusAndCategoryAndStatusNot(
            Campus campus,
            ReportCategory category,
            ReportStatus excludedStatus
    );
}
