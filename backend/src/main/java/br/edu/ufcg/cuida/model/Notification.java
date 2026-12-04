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
 * Notificacao emitida ao autor quando a situacao do seu relato muda (RF-10).
 */
@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_id", nullable = false)
    private User recipient;

    @Column(name = "report_id", nullable = false)
    private Long reportId;

    @Column(name = "report_title", nullable = false, length = 140)
    private String reportTitle;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 30)
    private ReportStatus newStatus;

    @Column(name = "institutional_response", length = 1000)
    private String institutionalResponse;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(name = "is_read", nullable = false)
    private boolean read;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Notification() {
        // Construtor padrao exigido pelo JPA.
    }

    public Notification(final User recipient, final Long reportId, final String reportTitle,
            final ReportStatus newStatus, final String institutionalResponse, final String message) {
        this.recipient = recipient;
        this.reportId = reportId;
        this.reportTitle = reportTitle;
        this.newStatus = newStatus;
        this.institutionalResponse = institutionalResponse;
        this.message = message;
        this.read = false;
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public User getRecipient() {
        return recipient;
    }

    public void setRecipient(final User recipient) {
        this.recipient = recipient;
    }

    public Long getReportId() {
        return reportId;
    }

    public void setReportId(final Long reportId) {
        this.reportId = reportId;
    }

    public String getReportTitle() {
        return reportTitle;
    }

    public void setReportTitle(final String reportTitle) {
        this.reportTitle = reportTitle;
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

    public String getMessage() {
        return message;
    }

    public void setMessage(final String message) {
        this.message = message;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(final boolean read) {
        this.read = read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(final LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
