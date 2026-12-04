package br.edu.ufcg.cuida.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * Registra uma alteracao de situacao e resposta institucional de um relato (RF-07, RF-08).
 */
@Entity
@Table(name = "report_status_history")
public class ReportStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_id", nullable = false)
    private Report report;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "changed_by_id", nullable = false)
    private User changedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", nullable = false, length = 30)
    private ReportStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 30)
    private ReportStatus newStatus;

    @Column(name = "institutional_response", length = 1000)
    private String institutionalResponse;

    @Column(name = "changed_at", nullable = false, updatable = false)
    private LocalDateTime changedAt;

    public ReportStatusHistory() {
        // Construtor padrao exigido pelo JPA.
    }

    public ReportStatusHistory(final Report report, final User changedBy, final ReportStatus previousStatus,
            final ReportStatus newStatus, final String institutionalResponse) {
        this.report = report;
        this.changedBy = changedBy;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.institutionalResponse = institutionalResponse;
    }

    @PrePersist
    protected void onCreate() {
        if (this.changedAt == null) {
            this.changedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public Report getReport() {
        return report;
    }

    public void setReport(final Report report) {
        this.report = report;
    }

    public User getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(final User changedBy) {
        this.changedBy = changedBy;
    }

    public ReportStatus getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(final ReportStatus previousStatus) {
        this.previousStatus = previousStatus;
    }

    public ReportStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(final ReportStatus newStatus) {
        this.newStatus = newStatus;
    }

    public String getInstitutionalResponse() {
        return institutionalResponse;
    }

    public void setInstitutionalResponse(final String institutionalResponse) {
        this.institutionalResponse = institutionalResponse;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(final LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }
}
