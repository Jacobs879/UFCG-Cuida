# Plano de Testes e Qualidade — UFCG Cuida (Seção 8)

## 1. Estratégia de Validação e Verificação

Para garantir a confiabilidade do sistema **UFCG Cuida**, foram combinadas:
- **Testes de Caixa-Preta (Funcionais e de Integração REST):** validam o comportamento externo da API (`MockMvc` + banco H2 com migrations Flyway) e do microsserviço Folium (`FastAPI TestClient`) a partir das entradas, pré-condições e pós-condições especificadas nos requisitos `RF-01` a `RF-12` e `RNF-01` a `RNF-09`.
- **Testes de Caixa-Branca (Unitários, Cobertura e Mutação):** validam fluxos internos, ramos condicionais, tratamento de exceções e fronteiras numéricas com **JUnit 5 + Mockito**, medindo cobertura via **JaCoCo** e eficácia do conjunto de testes via **Pitest**.
- **Análise Estática e Estilo de Código:** executadas automaticamente no build Gradle com **Checkstyle**, **PMD** e **SpotBugs**.

## 2. Casos de Teste Mapeados aos Requisitos

### 2.1 Testes de Caixa-Preta (Fluxos Principais e Secundários)

| Caso | Requisito | Cenário Testado | Resultado Esperado | Classe / Teste |
|---|---|---|---|---|
| **CP-01** | `RF-01`, `RNF/SEG-06` | Cadastro com e-mail institucional `@estudante.ufcg.edu.br` e rejeição de `@gmail.com` ou duplicado | `201 Created` com JWT para institucional; `400 Bad Request` para inválido/duplicado | `AuthServiceTest`, `ReportControllerIntegrationTest` |
| **CP-02** | `RF-02`, `RF-03`, `RNF/USA-03` | Registro de relato com campos mínimos (`campus`, `categoria`, `título`, `lat`, `lng`) | Relato salvo com status inicial `RECEBIDO` | `ReportControllerIntegrationTest` |
| **CP-03** | `RF-04`, `RNF/PER-07` | Validação de foto anexada (formato JPEG/PNG/WebP e limite de tamanho após compressão) | Aceita JPEG/PNG/WebP válidos até 700.000 chars; rejeita formato inválido ou excedente | `ReportServiceTest`, `ReportInputHelperTest` |
| **CP-04** | `RF-05`, `RNF/SEG-05`, `RNF/LEG-08` | Relato público anônimo por padrão e opt-in de primeiro nome | Exibe `"Anônimo"` por padrão; e-mail, matrícula e ID nunca aparecem no JSON | `ReportServiceTest`, `ReportControllerIntegrationTest` |
| **CP-05** | `RF-06`, `RF-09` | Filtragem por campus/categoria/situação e ordenação por mais recentes ou relevância | Lista ordenada retornada e mapa HTML gerado pelo serviço Folium | `ReportControllerIntegrationTest`, `test_map_service.py` |
| **CP-06** | `RF-07`, `RF-08`, `RF-10` | Bloqueio de triagem para usuário comum (`403`), atualização pela equipe de triagem (`200`), geração de histórico e notificação | Histórico gravado, notificação emitida e marcada como lida; status preservado se notificação falhar | `ReportServiceTest`, `NotificationServiceTest`, `ReportControllerIntegrationTest` |
| **CP-07** | `RF-11` | Solicitação de redefinição de senha para e-mail cadastrado e não cadastrado | Gera token em modo demo (`200`); `404` para e-mail inexistente; rejeita token expirado/usado | `AuthServiceTest`, `ReportControllerIntegrationTest` |
| **CP-08** | `RF-12` | Toggle de apoio coletivo ("Eu também") sem duplicação | Soma +1 no primeiro clique e subtrai -1 no segundo clique | `ReportServiceTest`, `ReportControllerIntegrationTest` |

### 2.2 Testes de Caixa-Branca (Limites, Cobertura e Segurança)

- **Validação de Token JWT (`JwtServiceTest`):** geração, extração de `AuthenticatedUser`, rejeição de token adulterado/vazio e rejeição de token expirado.
- **Cálculo Geográfico de Duplicatas (`ReportInputHelperTest`):** verificação de fronteira da fórmula de Haversine para o raio de 120 metros (`-7.2155` dentro do raio vs. `-7.2156` fora do raio).
- **Resiliência do Proxy de Mapa (`MapProxyServiceTest`):** verificação do payload JSON enviado ao Folium e lançamento de `MapServiceUnavailableException` (`503`) quando o serviço externo falha.
- **Escapamento HTML contra XSS no Folium (`test_map_service.py`):** títulos contendo `<script>alert(1)</script>` são escapados no HTML gerado antes da renderização no `<iframe>`.

## 3. Resultados Reais Coletados

### 3.1 Execução de Suítes Automatizadas

- **Backend (JUnit 5 + MockMvc + H2):** **28 testes executados**, **0 falhas**, **0 erros**, **0 ignorados**.
- **Map Service (Pytest):** **4 testes executados**, **4 aprovados** (100%).
- **Frontend (`tsc -b && vite build`):** **1.603 módulos compilados** sem erros de tipagem ou empacotamento.

### 3.2 Análise Estática e Estilo de Código (`backend/`)

| Ferramenta | Escopo | Violações / Bugs Encontrados | Relatório Gerado |
|---|---|---|---|
| **Checkstyle 10.21.4** | `checkstyleMain` + `checkstyleTest` | **0 violações** | `backend/build/reports/checkstyle/` |
| **PMD 7.11.0** | `pmdMain` (complexidade, design, boas práticas) | **0 violações** | `backend/build/reports/pmd/main.html` |
| **SpotBugs 4.8.6** | `spotbugsMain` (bytecode, segurança, corretude) | **0 bugs** | `backend/build/reports/spotbugs/main/spotbugs.html` |

### 3.3 Cobertura de Código — JaCoCo 0.8.12 (`backend/`)

| Escopo | Linhas Cobertas | Cobertura de Linhas | Branches Cobertos | Cobertura de Branches |
|---|---|---|---|---|
| **Global (excluindo bootstrap/config/DTOs)** | 594 / 694 | **85,6%** | 70 / 88 | **79,5%** |
| `br.edu.ufcg.cuida.service` | 267 / 272 | **98,2%** | 57 / 62 | **91,9%** |
| `br.edu.ufcg.cuida.security` | 74 / 74 | **100,0%** | 6 / 10 | **60,0%** |
| `br.edu.ufcg.cuida.controller` | 51 / 56 | **91,1%** | — | — |
| **Instruções Totais / Classes Totais** | 2.389 / 2.696 | **88,6%** | 32 / 32 classes | **100,0%** |

Relatório completo: `backend/build/reports/jacoco/test/html/index.html`.

### 3.4 Teste de Mutação — Pitest 1.15.8 (`backend/`)

Alvo: pacotes `br.edu.ufcg.cuida.service.*` e `br.edu.ufcg.cuida.security.*` (excluindo `SecurityConfig`).

| Métrica Pitest | Valor Obtido |
|---|---|
| Cobertura de linhas nas classes mutadas | **309 / 314 (98%)** |
| Mutantes gerados | **130** |
| Mutantes mortos (**Killed**) | **116 (89%)** |
| Força do conjunto de testes (**Test Strength**) | **92%** |
| Mutantes sem cobertura | **4** |

Relatório completo: `backend/build/reports/pitest/index.html`.
