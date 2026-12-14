from fastapi.testclient import TestClient
import re
from app.map_builder import build_reports_map

from app.campuses import CAMPUSES
from app.main import app

client = TestClient(app)


def test_health_endpoint():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["status"] == "UP"


def test_render_reports_map_with_osm_and_satellite_only_plus_bounds_and_modern_ui():
    response = client.post(
        "/map/reports",
        json={"campus": "CAMPINA_GRANDE", "reports": []},
    )
    assert response.status_code == 200
    assert "text/html" in response.headers["content-type"]
    html_text = response.text
    assert "leaflet" in html_text.lower()
    assert "cartocdn" not in html_text.lower()
    assert "tile.openstreetmap.fr/hot" not in html_text
    assert "World_Topo_Map" not in html_text
    assert "Mapa do Campus (Limpo)" not in html_text
    assert "Mapa Minimalista" not in html_text
    assert "OpenStreetMap (Detalhado)" not in html_text
    assert '"OpenStreetMap"' in html_text
    assert "World_Imagery" in html_text
    assert "Pontos de refer" not in html_text
    assert "Ocorr\\u00eancias relatadas" in html_text
    assert "map.setMinZoom(13)" in html_text
    assert "map.setMaxZoom(18)" in html_text
    assert "map.setMaxBounds(" in html_text
    assert "maxBoundsViscosity = 1.0" in html_text
    assert "border-radius: 12px" in html_text
    assert "text-decoration: none" in html_text
    assert "#DBEAFE" in html_text
    assert "ufcg-recenter-btn" in html_text
    assert "outline: none" in html_text
    assert "bottom: 28px; right: 16px;" in html_text
    assert "bindTooltip" not in html_text
    assert "Situação" in html_text


def test_render_reports_map_with_cluster_markers_escaped_html_and_no_tooltips():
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
    assert "MarkerCluster" in response.text or "markerClusterGroup" in response.text
    assert "bindTooltip" not in response.text


def test_render_picker_map_with_100m_guard_and_gps_listener():
    response = client.get("/map/picker?campus=PATOS&lat=-7.059168&lng=-37.274463")
    assert response.status_code == 200
    assert "text/html" in response.headers["content-type"]
    assert "UFCG_CUIDA_PICK_LOCATION" in response.text
    assert "UFCG_CUIDA_PICK_OUT_OF_BOUNDS" in response.text
    assert "UFCG_CUIDA_SET_GPS_LOCATION" in response.text
    assert "100 m" in response.text
    assert "L.polygon(" in response.text
    assert "map.setMinZoom(13)" in response.text
    assert "map.setMaxZoom(18)" in response.text
    assert "bindTooltip" not in response.text


def test_all_nine_campuses_render_polygons_without_tooltips():
    assert len(CAMPUSES) == 9
    for code, cfg in CAMPUSES.items():
        assert len(cfg.bounds) >= 4
        response = client.post("/map/reports", json={"campus": code, "reports": []})
        assert response.status_code == 200
        assert "L.polygon(" in response.text
        assert f"map.setMinZoom({cfg.min_zoom})" in response.text
        assert "bindTooltip" not in response.text


def test_reports_map_focuses_on_coordinates():
    rendered = build_reports_map(
        "CAMPINA_GRANDE", [], focus_lat=-7.2161, focus_lng=-35.9101
    )

    assert "[-7.2161, -35.9101]" in rendered
    assert re.search(r'"?zoom"?:\s*18\b', rendered)
    assert "L.circleMarker(" in rendered
    assert "#F97316" in rendered
    assert "bindTooltip" not in rendered


def test_reports_map_ignores_incomplete_focus():
    rendered = build_reports_map("CAMPINA_GRANDE", [], focus_lat=-7.2161)

    assert "[-7.214243, -35.907747]" in rendered
    assert re.search(r'"?zoom"?:\s*16\b', rendered)
    assert "L.circleMarker(" not in rendered
    assert "bindTooltip" not in rendered
