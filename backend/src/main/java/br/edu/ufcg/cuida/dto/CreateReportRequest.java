package br.edu.ufcg.cuida.dto;

import br.edu.ufcg.cuida.model.Campus;
import br.edu.ufcg.cuida.model.ReportCategory;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Payload de criacao de relato (RF-02, RF-03, RF-04, RF-05, RNF/USA-03).
 */
public class CreateReportRequest {

    @NotBlank(message = "Título é obrigatório.")
    @Size(min = 4, max = 140, message = "O título deve ter entre 4 e 140 caracteres.")
    private String title;

    @Size(max = 2000, message = "A descrição deve ter no máximo 2000 caracteres.")
    private String description;

    @NotNull(message = "Campus é obrigatório.")
    private Campus campus;

    @NotNull(message = "Categoria é obrigatória.")
    private ReportCategory category;

    @NotNull(message = "Localização no mapa (latitude) é obrigatória.")
    @DecimalMin(value = "-90.0", message = "Latitude inválida.")
    @DecimalMax(value = "90.0", message = "Latitude inválida.")
    private Double latitude;

    @NotNull(message = "Localização no mapa (longitude) é obrigatória.")
    @DecimalMin(value = "-180.0", message = "Longitude inválida.")
    @DecimalMax(value = "180.0", message = "Longitude inválida.")
    private Double longitude;

    @Size(max = 160, message = "O prédio ou área deve ter no máximo 160 caracteres.")
    private String locationDetail;

    private String photoData;

    private boolean showFirstName;

    public String getTitle() {
        return title;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(final String description) {
        this.description = description;
    }

    public Campus getCampus() {
        return campus;
    }

    public void setCampus(final Campus campus) {
        this.campus = campus;
    }

    public ReportCategory getCategory() {
        return category;
    }

    public void setCategory(final ReportCategory category) {
        this.category = category;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(final Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(final Double longitude) {
        this.longitude = longitude;
    }

    public String getLocationDetail() {
        return locationDetail;
    }

    public void setLocationDetail(final String locationDetail) {
        this.locationDetail = locationDetail;
    }

    public String getPhotoData() {
        return photoData;
    }

    public void setPhotoData(final String photoData) {
        this.photoData = photoData;
    }

    public boolean isShowFirstName() {
        return showFirstName;
    }

    public void setShowFirstName(final boolean showFirstName) {
        this.showFirstName = showFirstName;
    }
}
