package br.edu.ufcg.cuida.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import br.edu.ufcg.cuida.dto.ReportResponse;
import br.edu.ufcg.cuida.exception.MapServiceUnavailableException;
import br.edu.ufcg.cuida.model.Campus;
import br.edu.ufcg.cuida.model.Report;
import br.edu.ufcg.cuida.model.ReportCategory;
import br.edu.ufcg.cuida.model.ReportStatus;
import br.edu.ufcg.cuida.model.User;
import br.edu.ufcg.cuida.model.UserRole;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class MapProxyServiceTest {

    private MockRestServiceServer mockServer;
    private MapProxyService mapProxyService;

    @BeforeEach
    void setUp() {
        final RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost:8001");
        mockServer = MockRestServiceServer.bindTo(builder).build();
        mapProxyService = new MapProxyService(builder.build());
    }

    @Test
    void shouldProxyReportsMapHtmlFromFoliumService() {
        mockServer.expect(requestTo("http://localhost:8001/map/reports"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.campus").value("CAMPINA_GRANDE"))
                .andExpect(jsonPath("$.reports[0].title").value("Vazamento"))
                .andRespond(withSuccess("<html>folium-reports</html>", MediaType.TEXT_HTML));

        final User author = new User("a@ufcg.edu.br", "h", "Ana", "Ana", null, UserRole.USER);
        final Report report = new Report();
        report.setId(1L);
        report.setTitle("Vazamento");
        report.setCampus(Campus.CAMPINA_GRANDE);
        report.setCategory(ReportCategory.AGUA_INSTALACOES);
        report.setStatus(ReportStatus.RECEBIDO);
        report.setLatitude(-7.2145);
        report.setLongitude(-35.9088);
        report.setAuthor(author);

        final String reportsHtml = mapProxyService.renderReportsMap(
                null, List.of(ReportResponse.from(report, true, false)), null, null);
        assertTrue(reportsHtml.contains("folium-reports"));
        mockServer.verify();
    }

    @Test
    void shouldProxyReportsMapWithExplicitCampus() {
        mockServer.expect(requestTo("http://localhost:8001/map/reports"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.campus").value("CAMPINA_GRANDE_CCBS"))
                .andRespond(withSuccess("<html>ccbs-reports</html>", MediaType.TEXT_HTML));

        final String reportsHtml = mapProxyService.renderReportsMap(
                Campus.CAMPINA_GRANDE_CCBS, List.of(), null, null);
        assertTrue(reportsHtml.contains("ccbs-reports"));
        mockServer.verify();
    }

    @Test
    void shouldProxyPickerMapHtmlFromFoliumService() {
        mockServer.expect(requestTo("http://localhost:8001/map/picker?campus=PATOS&lat=-7.0642&lng=-37.2756"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("<html>folium-picker</html>", MediaType.TEXT_HTML));

        final String pickerHtml = mapProxyService.renderPickerMap(Campus.PATOS, -7.0642, -37.2756);
        assertTrue(pickerHtml.contains("folium-picker"));
        mockServer.verify();
    }

    @Test
    void shouldThrowMapServiceUnavailableWhenUpstreamFails() {
        mockServer.expect(requestTo("http://localhost:8001/map/picker?campus=CAMPINA_GRANDE"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withServerError());

        assertThrows(MapServiceUnavailableException.class,
                () -> mapProxyService.renderPickerMap(null, null, null));
    }

    @Test
    void shouldForwardFocusCoordinatesToFoliumService() {
        mockServer.expect(requestTo("http://localhost:8001/map/reports"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.focusLat").value(-7.2161))
                .andExpect(jsonPath("$.focusLng").value(-35.9101))
                .andRespond(withSuccess("<html>folium-focus</html>", MediaType.TEXT_HTML));

        final String html = mapProxyService.renderReportsMap(
                Campus.CAMPINA_GRANDE, List.of(), -7.2161, -35.9101);

        assertTrue(html.contains("folium-focus"));
        mockServer.verify();
    }
}
