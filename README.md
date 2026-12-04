# UFCG Cuida

Sistema web ("Reclame Aqui Universitário") para registro, visualização em mapa interativo e acompanhamento de problemas de infraestrutura nos campi da Universidade Federal de Campina Grande (UFCG).

## Arquitetura do Monorepo

- `backend/` — API REST em **Java 17 + Spring Boot 3.4** (Spring Security + JWT, Spring Data JPA, Flyway, PostgreSQL/H2, Swagger/OpenAPI) com suíte de qualidade (Checkstyle, PMD, SpotBugs, JaCoCo e Pitest).
- `map-service/` — Microsserviço em **Python 3 + FastAPI + Folium** responsável pela geração dos mapas interativos (`RNF/PROC-02`).
- `frontend/` — Aplicação Web responsiva em **React + TypeScript + Vite + Tailwind CSS**.
- `formal-spec/` — Especificação formal do domínio em **Alloy** (`ufcg_cuida.als`).
- `docs/` — Documentação arquitetural, plano de testes e resumos dos relatórios de qualidade.

## Como Executar com Docker Compose

```bash
docker compose up --build
```

- Frontend: `http://localhost:3000`
- Backend API / Swagger UI: `http://localhost:8080/swagger-ui.html`
- Map Service (Folium): `http://localhost:8001/health`

## Como Executar Localmente (Desenvolvimento)

### 1. Serviço de Mapa (`map-service/`)
```bash
cd map-service
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --host 0.0.0.0 --port 8001 --reload
```

### 2. Backend (`backend/`)
Requer PostgreSQL em execução (ou suba apenas o serviço `db` via `docker compose up -d db`).
```bash
cd backend
./gradlew bootRun
```

### 3. Frontend (`frontend/`)
```bash
cd frontend
npm install
npm run dev
```
Acesse `http://localhost:5173`.

## Contas de Demonstração (`DemoDataSeeder`)

Ao iniciar pela primeira vez com o banco vazio, o sistema cria automaticamente:
- **Usuário (Comunidade Acadêmica):** `usuario@estudante.ufcg.edu.br` / `Ufcg@2026`
- **Equipe de Triagem:** `triagem@prefeitura.ufcg.edu.br` / `Triagem@2026`

## Testes e Análise de Qualidade

```bash
# Backend: testes, estilo, análise estática, cobertura e mutação
cd backend
./gradlew clean test checkstyleMain checkstyleTest pmdMain spotbugsMain jacocoTestReport pitest

# Serviço de mapa
cd map-service
pytest -v

# Frontend
cd frontend
npm run build
```
