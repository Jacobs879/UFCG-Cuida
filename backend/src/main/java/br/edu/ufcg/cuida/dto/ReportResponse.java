package br.edu.ufcg.cuida.dto;

import br.edu.ufcg.cuida.model.Campus;
import br.edu.ufcg.cuida.model.Report;
import br.edu.ufcg.cuida.model.ReportCategory;
import br.edu.ufcg.cuida.model.ReportStatus;
import java.time.LocalDateTime;

/**
 * Representacao publica segura de um relato, garantindo anonimato conforme RNF/SEG-05 e RF-05.
 */
public class ReportResponse {

    private Long id;
    private String title;
    private String description;
    private Campus campus;
    private String campusLabel;
    private ReportCategory category;
    private String categoryLabel;
    private ReportStatus status;
    private String statusLabel;
    private String statusColor;
    private Double latitude;
    private Double longitude;
    private String locationDetail;
    private String photoData;
    private String authorDisplayName;
    private boolean authoredByCurrentUser;
    private int supportCount;
    private boolean supportedByCurrentUser;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Construtor a partir da entidade Report, sem jamais expor e-mail, matricula ou ID do autor.
     */
    public static ReportResponse from(final Report report, final boolean authoredByCurrentUser,
            final boolean supportedByCurrentUser) {
        final ReportResponse dto = new ReportResponse();
        dto.id = report.getId();
        dto.title = report.getTitle();
        dto.description = report.getDescription();
        dto.campus = report.getCampus();
        dto.campusLabel = report.getCampus().getLabel();
        dto.category = report.getCategory();
        dto.categoryLabel = report.getCategory().getLabel();
        dto.status = report.getStatus();
        dto.statusLabel = report.getStatus().getLabel();
        dto.statusColor = report.getStatus().getColorHex();
        dto.latitude = report.getLatitude();
        dto.longitude = report.getLongitude();
        dto.locationDetail = report.getLocationDetail();
        dto.photoData = report.getPhotoData();
        dto.authorDisplayName = report.isShowFirstName() ? report.getAuthor().getFirstName() : "Anônimo";
        dto.authoredByCurrentUser = authoredByCurrentUser;
        dto.supportCount = report.getSupportCount();
        dto.supportedByCurrentUser = supportedByCurrentUser;
        dto.createdAt = report.getCreatedAt();
        dto.updatedAt = report.getUpdatedAt();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Campus getCampus() {
        return campus;
    }

    public String getCampusLabel() {
        return campusLabel;
    }

    public ReportCategory getCategory() {
        return category;
    }

    public String getCategoryLabel() {
        return categoryLabel;
    }

    public ReportStatus getStatus() {
        return status;
    }

    public String getStatusLabel() {
        return statusLabel;
    }

    public String getStatusColor() {
        return statusColor;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public String getLocationDetail() {
        return locationDetail;
    }

    public String getPhotoData() {
        return photoData;
    }

    public String getAuthorDisplayName() {
        return authorDisplayName;
    }

    public boolean isAuthoredByCurrentUser() {
        return authoredByCurrentUser;
    }

    public int getSupportCount() {
        return supportCount;
    }

    public boolean isSupportedByCurrentUser() {
        return supportedByCurrentUser;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
