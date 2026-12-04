# Projeto Arquitetural — UFCG Cuida

## 1. Visão Geral da Arquitetura

O sistema **UFCG Cuida** adota uma arquitetura web distribuída em três serviços principais desacoplados, mantendo aderência estrita aos requisitos da Entrega 2 (`RNF/PROC-01` aplicação web, `RNF/PROC-02` geração de mapas via Python Folium, `RNF/ECO-09` hospedagem 100% gratuita e `RNF/LEG-08` LGPD):

1. **Frontend Web (`frontend/`)** — Single Page Application (SPA) responsiva desenvolvida em **React + TypeScript + Vite + Tailwind CSS**, compatível com navegadores de computador e celular (`RNF/USA-04`). Realiza a compressão de imagens no cliente via `<canvas>` antes do envio (`RNF/PER-07`).
2. **Backend API REST (`backend/`)** — Desenvolvido em **Java 17 LTS + Spring Boot 3.4 + Spring Data JPA + Spring Security (JWT) + Flyway**, seguindo o padrão arquitetural em camadas **Controller → Service → Repository**. Centraliza as regras de negócio (`RF-01` a `RF-12`), autenticação institucional (`@*.ufcg.edu.br`), anonimização pública (`RNF/SEG-05`) e documentação automática via Swagger/OpenAPI.
3. **Serviço de Mapas (`map-service/`)** — Microsserviço em **Python 3 + FastAPI + Folium** dedicado à renderização do mapa interativo de ocorrências (`RF-06`) e do mapa seletor de coordenadas (`RF-03`).

```mermaid
flowchart LR
    User["Navegador (Desktop / Mobile)"] -->|"HTTPS / JSON"| FE["Frontend React + Vite"]
    FE -->|"REST + JWT (/api/*)"| BE["Backend Spring Boot (Java 17)"]
    BE -->|"Spring Data JPA / Flyway"| DB[("PostgreSQL")]
    BE -->|"HTTP / JSON (/map/reports, /map/picker)"| MS["Map Service (Python + Folium)"]
    MS -->|"HTML Interativo (Leaflet)"| BE
    BE -->|"text/html"| FE
```

## 2. Estrutura de Camadas e Serviços no Backend

- **Camada de Segurança (`br.edu.ufcg.cuida.security`):**
  - `SecurityConfig`: configura sessões stateless, CORS e controle de acesso por perfil (`ROLE_USER` e `ROLE_TRIAGE`), restringindo `PATCH /api/reports/{id}/status` à equipe de triagem (`RF-08`).
  - `JwtService` e `JwtAuthenticationFilter`: assinam e validam JSON Web Tokens (HMAC-SHA256) e injetam `AuthenticatedUser` no contexto de segurança.
- **Camada de Controle (`br.edu.ufcg.cuida.controller`):**
  - `AuthController`: cadastro institucional, login e recuperação de senha (`RF-01`, `RF-11`).
  - `ReportController`: criação de relatos, filtros/ordenação, detecção de similares próximos, acompanhamento de "Meus relatos", atualização de situação e toggle "Eu também" (`RF-02` a `RF-09`, `RF-12`).
  - `NotificationController`: listagem, contagem de não lidas e marcação de leitura (`RF-10`).
  - `MapController`: expõe os mapas Folium para o frontend sem expor o microsserviço diretamente ao cliente.
  - `MetadataController` e `HealthController`: metadados dos 7 campi, 6 categorias e 5 situações, além de healthcheck.
- **Camada de Serviço (`br.edu.ufcg.cuida.service`):**
  - `AuthService`, `ReportService`, `ReportInputHelper`, `NotificationService` e `MapProxyService`.
- **Camada de Persistência (`br.edu.ufcg.cuida.repository` e `model`):**
  - Repositórios Spring Data JPA e entidades mapeadas com evolução controlada via **Flyway** (`V1__create_initial_schema.sql`).

## 3. Modelo Entidade-Relacionamento (Banco de Dados)

```mermaid
erDiagram
    USERS ||--o{ REPORTS : "cria (author_id)"
    USERS ||--o{ REPORT_SUPPORTS : "apoia (user_id)"
    USERS ||--o{ REPORT_STATUS_HISTORY : "altera (changed_by_id)"
    USERS ||--o{ NOTIFICATIONS : "recebe (recipient_id)"
    USERS ||--o{ PASSWORD_RESET_TOKENS : "solicita (user_id)"
    REPORTS ||--o{ REPORT_SUPPORTS : "recebe apoio (report_id)"
    REPORTS ||--o{ REPORT_STATUS_HISTORY : "registra historico (report_id)"

    USERS {
        bigint id PK
        varchar email UK
        varchar password_hash
        varchar first_name
        varchar full_name
        varchar registration_number
        varchar role
        timestamp created_at
    }

    REPORTS {
        bigint id PK
        varchar title
        varchar description
        varchar campus
        varchar category
        varchar status
        double latitude
        double longitude
        varchar location_detail
        text photo_data
        boolean show_first_name
        int support_count
        bigint author_id FK
        timestamp created_at
        timestamp updated_at
    }

    REPORT_STATUS_HISTORY {
        bigint id PK
        bigint report_id FK
        bigint changed_by_id FK
        varchar previous_status
        varchar new_status
        varchar institutional_response
        timestamp changed_at
    }

    REPORT_SUPPORTS {
        bigint id PK
        bigint report_id FK
        bigint user_id FK
        timestamp created_at
    }

    NOTIFICATIONS {
        bigint id PK
        bigint recipient_id FK
        bigint report_id
        varchar report_title
        varchar new_status
        varchar institutional_response
        varchar message
        boolean is_read
        timestamp created_at
    }

    PASSWORD_RESET_TOKENS {
        bigint id PK
        bigint user_id FK
        varchar token UK
        timestamp expires_at
        boolean used
        timestamp created_at
    }
```

## 4. Comunicação Frontend ↔ Folium (`postMessage`)

Para cumprir o `RNF/PROC-02` (uso obrigatório da biblioteca Python Folium) dentro de uma SPA React moderna:
1. O backend consulta os relatos já filtrados (`campus`, `category`, `status`) e envia apenas dados públicos anonimizados para o `map-service`.
2. O `map-service` constrói o mapa Leaflet via `folium.Map` e retorna HTML completo, exibido pelo frontend em `<iframe srcDoc={...}>`.
3. Cliques em **"Ver detalhes e apoiar"** nos popups (ou cliques no mapa seletor em "Relatar problema") disparam `window.parent.postMessage(...)`, permitindo que o React abra o modal do relato ou capture `(latitude, longitude)` sem recarregar a página.
4. Em caso de indisponibilidade do serviço de mapas, a interface exibe aviso e mantém a listagem textual (`RF-09`) plenamente funcional.

## 5. Infraestrutura e Implantação Gratuita (`RNF/ECO-09`)

- **Local / Containerização:** `docker-compose.yml` orquestra `PostgreSQL 16`, `map-service`, `backend` e `frontend` (Nginx).
- **Nuvem gratuita (produção):**
  - **Frontend:** Vercel (`frontend/vercel.json` com rewrite SPA).
  - **Backend e Map Service:** Render (containers Docker gratuitos via `backend/Dockerfile` e `map-service/Dockerfile`).
  - **Banco de Dados:** Neon PostgreSQL (plano gratuito gerenciado).
