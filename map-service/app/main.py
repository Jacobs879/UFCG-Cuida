from fastapi import FastAPI, Query
from fastapi.responses import HTMLResponse
from pydantic import BaseModel

from app.map_builder import build_picker_map, build_reports_map

app = FastAPI(title="UFCG Cuida Map Service (Folium)", version="1.0.0")


class MapMarkerPayload(BaseModel):
    id: int
    title: str
    categoryLabel: str = ""
    status: str = "RECEBIDO"
    statusLabel: str = "Recebido"
    statusColor: str = "#2563EB"
    latitude: float
    longitude: float
    locationDetail: str | None = None
    authorDisplayName: str = "Anônimo"
    supportCount: int = 0


class RenderMapRequest(BaseModel):
    campus: str = "CAMPINA_GRANDE"
    reports: list[MapMarkerPayload] = []
    focusLat: float | None = None
    focusLng: float | None = None
    focusZoom: int | None = None


@app.get("/health")
def health() -> dict[str, str]:
    return {"status": "UP", "service": "ufcg-cuida-map-service"}


@app.post("/map/reports", response_class=HTMLResponse)
def render_reports_map(payload: RenderMapRequest) -> HTMLResponse:
    rendered_html = build_reports_map(
        payload.campus,
        [report.model_dump() for report in payload.reports],
        focus_lat=payload.focusLat,
        focus_lng=payload.focusLng,
        focus_zoom=payload.focusZoom,
    )
    return HTMLResponse(content=rendered_html)


@app.get("/map/picker", response_class=HTMLResponse)
def render_picker_map(
    campus: str = Query(default="CAMPINA_GRANDE"),
    lat: float | None = Query(default=None),
    lng: float | None = Query(default=None),
) -> HTMLResponse:
    rendered_html = build_picker_map(campus, lat, lng)
    return HTMLResponse(content=rendered_html)
