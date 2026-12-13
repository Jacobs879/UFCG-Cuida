package br.edu.ufcg.cuida.service;

import br.edu.ufcg.cuida.dto.ReportResponse;
import br.edu.ufcg.cuida.exception.MapServiceUnavailableException;
import br.edu.ufcg.cuida.model.Campus;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Servico cliente que delega ao microsservico Python/Folium a geracao dos mapas HTML (RNF/PROC-02).
 */
@Service
public class MapProxyService {

    private static final int CONNECT_TIMEOUT_SECONDS = 5;
    private static final int READ_TIMEOUT_SECONDS = 10;

    private final RestClient restClient;

    @Autowired
    public MapProxyService(@Value("${app.map-service.url:http://localhost:8001}") final String mapServiceUrl) {
        this(buildHttp11Client(mapServiceUrl));
    }

    public MapProxyService(final RestClient restClient) {
        this.restClient = restClient;
    }

    private static RestClient buildHttp11Client(final String baseUrl) {
        final HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(CONNECT_TIMEOUT_SECONDS))
                .build();
        final JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(READ_TIMEOUT_SECONDS));
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }

    public String renderReportsMap(
            final Campus campus,
            final List<ReportResponse> reports,
            final Double focusLat,
            final Double focusLng
    ) {
        final Campus targetCampus = campus != null ? campus : Campus.CAMPINA_GRANDE;
        final List<MapMarkerPayload> markers = reports.stream()
                .map(report -> new MapMarkerPayload(
                        report.getId(),
                        report.getTitle(),
                        report.getCategoryLabel(),
                        report.getStatus().name(),
                        report.getStatusLabel(),
                        report.getStatusColor(),
                        report.getLatitude(),
                        report.getLongitude(),
                        report.getLocationDetail(),
                        report.getAuthorDisplayName(),
                        report.getSupportCount()
                ))
                .toList();

        final RenderMapRequest payload =
                new RenderMapRequest(targetCampus.name(), markers, focusLat, focusLng);

        try {
            return restClient.post()
                    .uri("/map/reports")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(String.class);
        } catch (RestClientException ex) {
            throw new MapServiceUnavailableException(
                    "Serviço de mapas Folium temporariamente indisponível. Utilize a listagem abaixo.", ex);
        }
    }

    public String renderPickerMap(final Campus campus, final Double selectedLat, final Double selectedLng) {
        final Campus targetCampus = campus != null ? campus : Campus.CAMPINA_GRANDE;
        try {
            return restClient.get()
                    .uri(uriBuilder -> {
                        final var builder = uriBuilder
                                .path("/map/picker")
                                .queryParam("campus", targetCampus.name());
                        if (selectedLat != null && selectedLng != null) {
                            builder.queryParam("lat", selectedLat).queryParam("lng", selectedLng);
                        }
                        return builder.build();
                    })
                    .retrieve()
                    .body(String.class);
        } catch (RestClientException ex) {
            throw new MapServiceUnavailableException(
                    "Serviço de seleção no mapa Folium temporariamente indisponível.", ex);
        }
    }

    /**
     * Payload enviado para geracao do mapa de ocorrencias no servico Python/Folium.
     */
    public record RenderMapRequest(
            String campus,
            List<MapMarkerPayload> reports,
            Double focusLat,
            Double focusLng
    ) {
    }

    /**
     * Marcador individual serializado para o servico Folium.
     */
    public record MapMarkerPayload(
            Long id,
            String title,
            String categoryLabel,
            String status,
            String statusLabel,
            String statusColor,
            double latitude,
            double longitude,
            String locationDetail,
            String authorDisplayName,
            int supportCount
    ) {
    }
}
