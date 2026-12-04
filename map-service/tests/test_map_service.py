from fastapi.testclient import TestClient

from app.main import app

client = TestClient(app)


def test_health_endpoint():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["status"] == "UP"


def test_render_empty_reports_map():
    response = client.post(
        "/map/reports",
        json={"campus": "CAMPINA_GRANDE", "reports": []},
    )
    assert response.status_code == 200
    assert "text/html" in response.headers["content-type"]
    assert "leaflet" in response.text.lower()
    assert "Situação" in response.text


def test_render_reports_map_with_markers_and_escaped_html():
    response = client.post(
        "/map/reports",
        json={
            "campus": "CAMPINA_GRANDE",
            "reports": [
                {
                    "id": 42,
                    "title": "Lâmpada queimada <script>alert(1)</script>",
                    "categoryLabel": "Iluminação",
                    "status": "EM_ANALISE",
                    "statusLabel": "Em análise",
                    "statusColor": "#D97706",
                    "latitude": -7.2145,
                    "longitude": -35.9088,
                    "locationDetail": "Bloco CN",
                    "authorDisplayName": "Anônimo",
                    "supportCount": 7,
                }
            ],
        },
    )
    assert response.status_code == 200
    assert "<script>alert(1)</script>" not in response.text
    assert "&lt;script&gt;alert(1)&lt;/script&gt;" in response.text
    assert "UFCG_CUIDA_SELECT_REPORT" in response.text
    assert "reportId:42" in response.text


def test_render_picker_map():
    response = client.get("/map/picker?campus=PATOS&lat=-7.0642&lng=-37.2756")
    assert response.status_code == 200
    assert "text/html" in response.headers["content-type"]
    assert "UFCG_CUIDA_PICK_LOCATION" in response.text
    assert "Toque ou clique no ponto exato" in response.text
