package br.edu.ufcg.cuida.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.edu.ufcg.cuida.model.User;
import br.edu.ufcg.cuida.model.UserRole;
import br.edu.ufcg.cuida.repository.UserRepository;
import br.edu.ufcg.cuida.service.MapProxyService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReportControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private MapProxyService mapProxyService;

    @BeforeEach
    void setUpTriageAccount() {
        if (!userRepository.existsByEmailIgnoreCase("triagem.test@prefeitura.ufcg.edu.br")) {
            userRepository.save(new User(
                    "triagem.test@prefeitura.ufcg.edu.br",
                    passwordEncoder.encode("Triagem@2026"),
                    "Triagem",
                    "Equipe Triagem Teste",
                    "SIAPE-100",
                    UserRole.TRIAGE
            ));
        }
    }

    @Test
    void shouldExecuteFullReportSupportTriageAndNotificationFlow() throws Exception {
        // 1. Cadastro de usuario institucional (RF-01)
        final String uniqueEmail = "aluno." + System.nanoTime() + "@estudante.ufcg.edu.br";
        final String registerPayload = """
                {
                  "fullName": "Lucas Oliveira",
                  "email": "%s",
                  "password": "MinhaSenha@123",
                  "registrationNumber": "123110888"
                }
                """.formatted(uniqueEmail);

        final MvcResult regResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.firstName").value("Lucas"))
                .andReturn();

        final String userToken = extractToken(regResult);

        // 2. Usuario cria relato anonimo por padrao (RF-02, RF-03, RF-05, RNF/SEG-05)
        final String reportPayload = """
                {
                  "title": "Falta de iluminação no estacionamento",
                  "description": "Dois refletores queimados",
                  "campus": "CAMPINA_GRANDE",
                  "category": "ILUMINACAO",
                  "latitude": -7.2145,
                  "longitude": -35.9088,
                  "locationDetail": "Estacionamento CAA",
                  "showFirstName": false
                }
                """;

        final MvcResult createdResult = mockMvc.perform(post("/api/reports")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reportPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("RECEBIDO"))
                .andExpect(jsonPath("$.authorDisplayName").value("Anônimo"))
                .andExpect(content().string(not(containsString(uniqueEmail))))
                .andExpect(content().string(not(containsString("123110888"))))
                .andReturn();

        final long reportId = objectMapper.readTree(createdResult.getResponse().getContentAsString())
                .get("id").asLong();

        // 3. Usuario apoia o relato com "Eu tambem" (RF-12)
        mockMvc.perform(post("/api/reports/{id}/support", reportId)
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.supportCount").value(1))
                .andExpect(jsonPath("$.supportedByCurrentUser").value(true));

        // 4. Usuario comum nao pode alterar situacao (RF-08) -> 403
        mockMvc.perform(patch("/api/reports/{id}/status", reportId)
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"EM_ANALISE\",\"institutionalResponse\":\"Tentativa\"}"))
                .andExpect(status().isForbidden());

        // 5. Login da equipe de triagem e atualizacao de situacao (RF-08 + RF-10)
        final MvcResult triageLogin = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"triagem.test@prefeitura.ufcg.edu.br\",\"password\":\"Triagem@2026\"}"))
                .andExpect(status().isOk())
                .andReturn();

        final String triageToken = extractToken(triageLogin);

        mockMvc.perform(patch("/api/reports/{id}/status", reportId)
                        .header("Authorization", "Bearer " + triageToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"ENCAMINHADO\",\"institutionalResponse\":\"OS aberta na elétrica\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.report.status").value("ENCAMINHADO"))
                .andExpect(jsonPath("$.history", hasSize(1)));

        // 5.1 Resumo agregado do campus reflete o relato encaminhado, sem dados pessoais
        mockMvc.perform(get("/api/reports/summary?campus=CAMPINA_GRANDE")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.encaminhado").value(greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.recebido").isNumber())
                .andExpect(jsonPath("$.emAnalise").isNumber())
                .andExpect(jsonPath("$.resolvido").isNumber())
                .andExpect(jsonPath("$.rejeitado").isNumber())
                .andExpect(content().string(not(containsString(uniqueEmail))));

        // 6. Autor visualiza notificacao, marca como lida e consulta seus relatos (RF-07, RF-10)
        final MvcResult notifResult = mockMvc.perform(get("/api/notifications")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].newStatus").value("ENCAMINHADO"))
                .andReturn();

        final long notifId = objectMapper.readTree(notifResult.getResponse().getContentAsString())
                .get(0).get("id").asLong();

        mockMvc.perform(get("/api/notifications/unread-count")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1));

        mockMvc.perform(patch("/api/notifications/{id}/read", notifId)
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.read").value(true));

        mockMvc.perform(get("/api/reports/mine")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(reportId));

        mockMvc.perform(get("/api/reports?campus=CAMPINA_GRANDE&sortBy=relevance")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(reportId));

        // 7. Endpoints de mapa Folium retornam HTML (RNF/PROC-02, RF-03, RF-06)
        when(mapProxyService.renderReportsMap(any(), any(), any(), any()))
                .thenReturn("<html><body>Folium OK</body></html>");
        mockMvc.perform(get("/api/map/reports?campus=CAMPINA_GRANDE")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Folium OK")));

        when(mapProxyService.renderPickerMap(any(), any(), any())).thenReturn("<html><body>Picker OK</body></html>");
        mockMvc.perform(get("/api/map/picker?campus=CAMPINA_GRANDE")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Picker OK")));

        // 8. Recuperacao e redefinicao de senha em modo demo (RF-11)
        final MvcResult forgotResult = mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + uniqueEmail + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.demoMode").value(true))
                .andExpect(jsonPath("$.resetToken").isNotEmpty())
                .andReturn();

        final String resetToken = objectMapper.readTree(forgotResult.getResponse().getContentAsString())
                .get("resetToken").asText();

        mockMvc.perform(post("/api/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + resetToken + "\",\"newPassword\":\"NovaSenha@456\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + uniqueEmail + "\",\"password\":\"NovaSenha@456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());

        // 9. Exclusao de relato: terceiro bloqueado (403) e autor ou triagem consegue excluir (204 -> 404)
        final String thirdUserEmail = "terceiro." + System.nanoTime() + "@estudante.ufcg.edu.br";
        final MvcResult thirdReg = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Pedro Souza",
                                  "email": "%s",
                                  "password": "MinhaSenha@123"
                                }
                                """.formatted(thirdUserEmail)))
                .andExpect(status().isCreated())
                .andReturn();
        final String thirdToken = extractToken(thirdReg);

        mockMvc.perform(delete("/api/reports/{id}", reportId)
                        .header("Authorization", "Bearer " + thirdToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/reports/{id}", reportId)
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/reports/{id}", reportId)
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRequireAuthenticationAndExposePublicMetadataAndHealth() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/api/metadata"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.campuses", hasSize(9)))
                .andExpect(jsonPath("$.categories", hasSize(6)))
                .andExpect(jsonPath("$.statuses", hasSize(5)));

        mockMvc.perform(get("/api/reports"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/reports/summary"))
                .andExpect(status().isUnauthorized());
    }

    private String extractToken(final MvcResult result) throws Exception {
        final JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("token").asText();
    }
}
