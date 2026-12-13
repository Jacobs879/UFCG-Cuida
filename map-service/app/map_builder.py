import html
import json
import folium
from branca.element import MacroElement, Template
from folium.plugins import MarkerCluster

from app.campuses import CampusConfig, get_campus_config

MAX_PICKER_DISTANCE_METERS = 100
MAX_MAP_ZOOM = 18

STATUS_ICON_COLORS: dict[str, str] = {
    "RECEBIDO": "blue",
    "EM_ANALISE": "orange",
    "ENCAMINHADO": "purple",
    "RESOLVIDO": "green",
    "REJEITADO": "red",
}

STATUS_BADGE_COLORS: dict[str, str] = {
    "RECEBIDO": "#2563EB",
    "EM_ANALISE": "#D97706",
    "ENCAMINHADO": "#7C3AED",
    "RESOLVIDO": "#16A34A",
    "REJEITADO": "#DC2626",
}

MAP_UI_CSS = """
<style>
  path.leaflet-interactive:focus,
  .leaflet-interactive:focus,
  .leaflet-container *:focus {
      outline: none !important;
  }
  .leaflet-control-zoom,
  .leaflet-bar {
      border: 1px solid #E2E8F0 !important;
      border-radius: 12px !important;
      overflow: hidden;
      box-shadow: 0 2px 10px rgba(15, 23, 42, 0.10) !important;
  }
  .leaflet-control-zoom a {
      width: 34px !important;
      height: 34px !important;
      line-height: 34px !important;
      background: rgba(255, 255, 255, 0.96) !important;
      color: #0F172A !important;
      font-family: Inter, system-ui, sans-serif;
      font-size: 16px !important;
      font-weight: 600;
      text-decoration: none !important;
      border-bottom-color: #E2E8F0 !important;
      transition: background-color 0.15s ease, color 0.15s ease;
  }
  .leaflet-control-zoom a:hover,
  .leaflet-control-zoom a:focus {
      background: #DBEAFE !important;
      color: #0B3B75 !important;
      text-decoration: none !important;
  }
  .leaflet-control-zoom a.leaflet-disabled {
      color: #94A3B8 !important;
      background: #F8FAFC !important;
  }
  .ufcg-recenter-btn {
      position: fixed;
      top: 92px;
      left: 10px;
      z-index: 9999;
      width: 34px;
      height: 34px;
      background: rgba(255, 255, 255, 0.96);
      color: #0F172A;
      border: 1px solid #E2E8F0;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      cursor: pointer;
      box-shadow: 0 2px 10px rgba(15, 23, 42, 0.10);
      padding: 0;
      transition: background-color 0.15s ease, color 0.15s ease, border-color 0.15s ease;
  }
  .ufcg-recenter-btn:hover {
      background: #DBEAFE;
      color: #0B3B75;
      border-color: #BFDBFE;
  }
  .leaflet-control-layers {
      border: 1px solid #E2E8F0 !important;
      border-radius: 12px !important;
      box-shadow: 0 2px 10px rgba(15, 23, 42, 0.10) !important;
      background: rgba(255, 255, 255, 0.96) !important;
      backdrop-filter: blur(6px);
      font-family: Inter, system-ui, sans-serif;
      font-size: 12px;
      color: #0F172A;
      overflow: hidden;
  }
  .leaflet-control-layers-toggle {
      width: 36px !important;
      height: 36px !important;
      background-size: 20px 20px !important;
  }
  .leaflet-control-layers-expanded {
      padding: 10px 14px !important;
  }
  .leaflet-control-layers-separator {
      border-top-color: #E2E8F0 !important;
      margin: 6px 0 !important;
  }
  .leaflet-control-layers label {
      display: flex;
      align-items: center;
      gap: 6px;
      padding: 2px 0;
      cursor: pointer;
      font-weight: 500;
  }
  .leaflet-control-layers input {
      accent-color: #0B3B75;
      cursor: pointer;
  }
  .leaflet-control-scale-line {
      border-color: #94A3B8 !important;
      background: rgba(255, 255, 255, 0.88) !important;
      border-radius: 0 0 6px 6px;
      color: #334155 !important;
      font-family: Inter, system-ui, sans-serif;
  }
</style>
"""


class MapViewportElement(MacroElement):
    """Configura limites de zoom (min/max), limites da cidade e acao do botao de centralizar."""

    def __init__(self, map_var: str, campus: CampusConfig) -> None:
        super().__init__()
        south, west = campus.city_bounds[0]
        north, east = campus.city_bounds[1]
        self._template = Template(
            f"""
            {{% macro script(this, kwargs) %}}
            (function() {{
                var map = {map_var};
                map.setMinZoom({campus.min_zoom});
                map.setMaxZoom({MAX_MAP_ZOOM});
                map.setMaxBounds([[{south}, {west}], [{north}, {east}]]);
                map.options.maxBoundsViscosity = 1.0;
                var recenterBtn = document.getElementById('ufcg-recenter-btn');
                if (recenterBtn) {{
                    recenterBtn.addEventListener('click', function() {{
                        map.flyTo([{campus.latitude}, {campus.longitude}], {campus.zoom}, {{ duration: 0.5 }});
                    }});
                }}
            }})();
            {{% endmacro %}}
            """
        )


class ClickPickerElement(MacroElement):
    """Injeta listener Leaflet para selecao de ponto com validacao de 100m do perimetro e suporte a GPS."""

    def __init__(
        self,
        map_var: str,
        campus: CampusConfig,
        initial_lat: float | None,
        initial_lng: float | None,
    ) -> None:
        super().__init__()
        initial_marker_js = ""
        if initial_lat is not None and initial_lng is not None:
            initial_marker_js = (
                f"pickerMarker = L.marker([{initial_lat}, {initial_lng}]).addTo(map);"
            )
        polygon_json = json.dumps([[pt[0], pt[1]] for pt in campus.bounds])

        self._template = Template(
            f"""
            {{% macro script(this, kwargs) %}}
            (function() {{
                var map = {map_var};
                var pickerMarker = null;
                var campusPolygon = {polygon_json};
                var maxDistanceMeters = {MAX_PICKER_DISTANCE_METERS};
                var campusCenter = [{campus.latitude}, {campus.longitude}];
                {initial_marker_js}
                map.getContainer().style.cursor = 'crosshair';

                function toRad(deg) {{
                    return deg * Math.PI / 180.0;
                }}

                function haversineMeters(lat1, lon1, lat2, lon2) {{
                    var R = 6371000.0;
                    var dLat = toRad(lat2 - lat1);
                    var dLon = toRad(lon2 - lon1);
                    var a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                            Math.cos(toRad(lat1)) * Math.cos(toRad(lat2)) *
                            Math.sin(dLon / 2) * Math.sin(dLon / 2);
                    return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
                }}

                function isPointInPolygon(lat, lng, poly) {{
                    var inside = false;
                    var j = poly.length - 1;
                    for (var i = 0; i < poly.length; i++) {{
                        var latI = poly[i][0], lngI = poly[i][1];
                        var latJ = poly[j][0], lngJ = poly[j][1];
                        var crosses = (latI > lat) !== (latJ > lat);
                        if (crosses) {{
                            var intersectLng = (lngJ - lngI) * (lat - latI) / (latJ - latI) + lngI;
                            if (lng < intersectLng) {{
                                inside = !inside;
                            }}
                        }}
                        j = i;
                    }}
                    return inside;
                }}

                function distancePointToSegmentMeters(lat, lng, p1, p2) {{
                    var cosLat = Math.cos(toRad(lat));
                    var dx = (p2[1] - p1[1]) * cosLat;
                    var dy = p2[0] - p1[0];
                    var lenSq = dx * dx + dy * dy;
                    if (lenSq === 0) {{
                        return haversineMeters(lat, lng, p1[0], p1[1]);
                    }}
                    var px = (lng - p1[1]) * cosLat;
                    var py = lat - p1[0];
                    var ratio = Math.max(0, Math.min(1, (px * dx + py * dy) / lenSq));
                    var projLat = p1[0] + ratio * (p2[0] - p1[0]);
                    var projLng = p1[1] + ratio * (p2[1] - p1[1]);
                    return haversineMeters(lat, lng, projLat, projLng);
                }}

                function distanceToPolygonMeters(lat, lng) {{
                    if (!campusPolygon || campusPolygon.length < 3) {{
                        return haversineMeters(lat, lng, campusCenter[0], campusCenter[1]);
                    }}
                    if (isPointInPolygon(lat, lng, campusPolygon)) {{
                        return 0.0;
                    }}
                    var minDist = Infinity;
                    for (var i = 0; i < campusPolygon.length - 1; i++) {{
                        var d = distancePointToSegmentMeters(lat, lng, campusPolygon[i], campusPolygon[i + 1]);
                        if (d < minDist) {{
                            minDist = d;
                        }}
                    }}
                    return minDist;
                }}

                function showPickerAlert(msg) {{
                    var el = document.getElementById('ufcg-picker-alert');
                    if (el) {{
                        el.textContent = msg;
                        el.style.display = 'block';
                    }}
                }}

                function hidePickerAlert() {{
                    var el = document.getElementById('ufcg-picker-alert');
                    if (el) {{
                        el.style.display = 'none';
                    }}
                }}

                function handleCoordinatePick(rawLat, rawLng, flyToPoint) {{
                    var lat = Number(Number(rawLat).toFixed(6));
                    var lng = Number(Number(rawLng).toFixed(6));
                    var dist = distanceToPolygonMeters(lat, lng);
                    var roundedDist = Math.round(dist);

                    if (dist > maxDistanceMeters) {{
                        showPickerAlert(
                            'Fora da área permitida (' + roundedDist + ' m do campus — máximo: ' +
                            maxDistanceMeters + ' m).'
                        );
                        if (window.parent) {{
                            window.parent.postMessage({{
                                type: 'UFCG_CUIDA_PICK_OUT_OF_BOUNDS',
                                distanceMeters: roundedDist,
                                maxDistanceMeters: maxDistanceMeters
                            }}, '*');
                        }}
                        return;
                    }}

                    hidePickerAlert();
                    if (pickerMarker) {{
                        pickerMarker.setLatLng([lat, lng]);
                    }} else {{
                        pickerMarker = L.marker([lat, lng]).addTo(map);
                    }}
                    if (flyToPoint) {{
                        map.flyTo([lat, lng], Math.min(Math.max(map.getZoom(), 17), {MAX_MAP_ZOOM}), {{ duration: 0.5 }});
                    }}
                    if (window.parent) {{
                        window.parent.postMessage({{
                            type: 'UFCG_CUIDA_PICK_LOCATION',
                            lat: lat,
                            lng: lng,
                            distanceMeters: roundedDist
                        }}, '*');
                    }}
                }}

                map.on('click', function(e) {{
                    handleCoordinatePick(e.latlng.lat, e.latlng.lng, false);
                }});

                window.addEventListener('message', function(event) {{
                    var data = event.data;
                    if (!data || typeof data !== 'object') return;
                    if (data.type === 'UFCG_CUIDA_SET_GPS_LOCATION' &&
                        typeof data.lat === 'number' && typeof data.lng === 'number') {{
                        handleCoordinatePick(data.lat, data.lng, true);
                    }}
                }});
            }})();
            {{% endmacro %}}
            """
        )


def _create_base_map(
    campus: CampusConfig,
    center_lat: float | None = None,
    center_lng: float | None = None,
    zoom_start: int | None = None,
) -> folium.Map:
    south, west = campus.city_bounds[0]
    north, east = campus.city_bounds[1]
    target_lat = campus.latitude if center_lat is None else center_lat
    target_lng = campus.longitude if center_lng is None else center_lng
    raw_zoom = campus.zoom if zoom_start is None else zoom_start
    clamped_zoom = max(campus.min_zoom, min(raw_zoom, MAX_MAP_ZOOM))
    fmap = folium.Map(
        location=[target_lat, target_lng],
        zoom_start=clamped_zoom,
        min_zoom=campus.min_zoom,
        max_zoom=MAX_MAP_ZOOM,
        max_bounds=True,
        min_lat=south,
        max_lat=north,
        min_lon=west,
        max_lon=east,
        tiles=None,
        control_scale=True,
    )
    fmap.get_root().header.add_child(folium.Element(MAP_UI_CSS))

    folium.TileLayer(
        "OpenStreetMap",
        name="OpenStreetMap",
        show=True,
        control=True,
        min_zoom=campus.min_zoom,
        max_zoom=MAX_MAP_ZOOM,
        max_native_zoom=MAX_MAP_ZOOM,
    ).add_to(fmap)
    folium.TileLayer(
        tiles="https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}",
        attr="Esri WorldImagery",
        name="Satélite",
        show=False,
        control=True,
        min_zoom=campus.min_zoom,
        max_zoom=MAX_MAP_ZOOM,
        max_native_zoom=MAX_MAP_ZOOM,
    ).add_to(fmap)

    recenter_html = """
    <button type="button" id="ufcg-recenter-btn" class="ufcg-recenter-btn"
            title="Centralizar no campus" aria-label="Centralizar no campus">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor"
             stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <circle cx="12" cy="12" r="7"></circle>
            <circle cx="12" cy="12" r="2.2" fill="currentColor" stroke="none"></circle>
            <line x1="12" y1="2" x2="12" y2="5"></line>
            <line x1="12" y1="19" x2="12" y2="22"></line>
            <line x1="2" y1="12" x2="5" y2="12"></line>
            <line x1="19" y1="12" x2="22" y2="12"></line>
        </svg>
    </button>
    """
    fmap.get_root().html.add_child(folium.Element(recenter_html))
    fmap.add_child(MapViewportElement(fmap.get_name(), campus))
    return fmap


def _add_spotlight_mask(fmap: folium.Map, campus: CampusConfig) -> None:
    if len(campus.bounds) < 3:
        return
    outer_ring = [[-85.0, -179.0], [-85.0, 179.0], [85.0, 179.0], [85.0, -179.0], [-85.0, -179.0]]
    hole_ring = [[pt[0], pt[1]] for pt in campus.bounds]
    folium.Polygon(
        locations=[outer_ring, hole_ring],
        color="none",
        weight=0,
        fill=True,
        fill_color="#0F172A",
        fill_opacity=0.08,
        interactive=False,
    ).add_to(fmap)


def _add_campus_boundary(fmap: folium.Map, campus: CampusConfig) -> None:
    if len(campus.bounds) < 3:
        return

    _add_spotlight_mask(fmap, campus)
    folium.Polygon(
        locations=list(campus.bounds),
        color="#0B3B75",
        weight=2,
        dash_array="6",
        fill=True,
        fill_color="#1D4ED8",
        fill_opacity=0.06,
        interactive=False,
    ).add_to(fmap)


def build_reports_map(
    campus_code: str | None,
    reports: list[dict],
    focus_lat: float | None = None,
    focus_lng: float | None = None,
    focus_zoom: int | None = None,
) -> str:
    campus = get_campus_config(campus_code)
    has_focus = focus_lat is not None and focus_lng is not None
    center_lat = focus_lat if has_focus else campus.latitude
    center_lng = focus_lng if has_focus else campus.longitude
    requested_zoom = (
        focus_zoom
        if has_focus and focus_zoom is not None
        else (MAX_MAP_ZOOM if has_focus else campus.zoom)
    )
    fmap = _create_base_map(
        campus,
        center_lat=center_lat,
        center_lng=center_lng,
        zoom_start=requested_zoom,
    )
    _add_campus_boundary(fmap, campus)

    cluster = MarkerCluster(
        name="Ocorrências relatadas",
        options={
            "maxClusterRadius": 35,
            "spiderfyOnMaxZoom": True,
            "showCoverageOnHover": False,
        },
    ).add_to(fmap)

    for report in reports:
        report_id = int(report["id"])
        title = html.escape(str(report.get("title", "Ocorrência")))
        category = html.escape(str(report.get("categoryLabel", "")))
        status_code = str(report.get("status", "RECEBIDO"))
        status_label = html.escape(str(report.get("statusLabel", status_code)))
        badge_color = STATUS_BADGE_COLORS.get(status_code, "#2563EB")
        icon_color = STATUS_ICON_COLORS.get(status_code, "blue")
        location_detail = html.escape(str(report.get("locationDetail") or "Ponto marcado no campus"))
        author_display = html.escape(str(report.get("authorDisplayName") or "Anônimo"))
        support_count = int(report.get("supportCount", 0))

        popup_html = f"""
        <div style="font-family: Inter, system-ui, sans-serif; min-width: 220px; max-width: 260px;">
            <div style="display:flex; align-items:center; justify-content:space-between; margin-bottom:6px;">
                <span style="background:{badge_color}; color:#fff; font-size:11px; font-weight:600;
                             padding:2px 8px; border-radius:999px;">{status_label}</span>
                <span style="font-size:11px; color:#475569; font-weight:600;">👍 {support_count}</span>
            </div>
            <div style="font-weight:700; font-size:13px; color:#0F172A; margin-bottom:4px;">{title}</div>
            <div style="font-size:11px; color:#334155; margin-bottom:2px;"><b>Categoria:</b> {category}</div>
            <div style="font-size:11px; color:#334155; margin-bottom:2px;"><b>Local:</b> {location_detail}</div>
            <div style="font-size:11px; color:#64748B; margin-bottom:8px;">Por: {author_display}</div>
            <button type="button"
                onclick="window.parent && window.parent.postMessage({{type:'UFCG_CUIDA_SELECT_REPORT', reportId:{report_id}}}, '*')"
                style="width:100%; background:#0B3B75; color:#fff; border:none; border-radius:6px;
                       padding:6px 10px; font-size:12px; font-weight:600; cursor:pointer;">
                Ver detalhes e apoiar
            </button>
        </div>
        """

        folium.Marker(
            location=[float(report["latitude"]), float(report["longitude"])],
            popup=folium.Popup(popup_html, max_width=280),
            icon=folium.Icon(color=icon_color, icon="exclamation-sign"),
        ).add_to(cluster)

    if has_focus:
        folium.CircleMarker(
            location=[focus_lat, focus_lng],
            radius=18,
            color="#F97316",
            weight=4,
            fill=True,
            fill_color="#F97316",
            fill_opacity=0.25,
            interactive=False,
        ).add_to(fmap)
        
    legend_html = """
    <div style="position: fixed; bottom: 28px; right: 16px; z-index: 9999; background: rgba(255,255,255,0.96);
                border: 1px solid #E2E8F0; border-radius: 12px; padding: 9px 12px;
                font-family: Inter, system-ui, sans-serif; font-size: 11px; color: #0F172A;
                box-shadow: 0 2px 10px rgba(15,23,42,0.10);">
        <div style="font-weight:700; margin-bottom:4px;">Situação</div>
        <div><span style="color:#2563EB;">●</span> Recebido</div>
        <div><span style="color:#D97706;">●</span> Em análise</div>
        <div><span style="color:#7C3AED;">●</span> Encaminhado</div>
        <div><span style="color:#16A34A;">●</span> Resolvido</div>
        <div><span style="color:#DC2626;">●</span> Rejeitado</div>
    </div>
    """
    fmap.get_root().html.add_child(folium.Element(legend_html))
    folium.LayerControl(collapsed=True, position="topright").add_to(fmap)
    return fmap.get_root().render()


def build_picker_map(campus_code: str | None, selected_lat: float | None, selected_lng: float | None) -> str:
    campus = get_campus_config(campus_code)
    fmap = _create_base_map(campus)
    if selected_lat is not None and selected_lng is not None:
        fmap.location = [selected_lat, selected_lng]

    _add_campus_boundary(fmap, campus)
    fmap.add_child(ClickPickerElement(fmap.get_name(), campus, selected_lat, selected_lng))

    hint_html = """
    <div style="position: fixed; top: 12px; left: 50%; transform: translateX(-50%); z-index: 9999;
                background: rgba(11,59,117,0.92); color: #fff; border-radius: 999px; padding: 6px 14px;
                font-family: Inter, system-ui, sans-serif; font-size: 12px; font-weight: 600;
                box-shadow: 0 2px 8px rgba(15,23,42,0.2); white-space: nowrap;">
        Clique dentro ou até 100 m do campus para marcar o problema
    </div>
    <div id="ufcg-picker-alert"
         style="display: none; position: fixed; top: 48px; left: 50%; transform: translateX(-50%); z-index: 9999;
                background: #FEF2F2; color: #991B1B; border: 1px solid #FCA5A5; border-radius: 10px;
                padding: 6px 12px; font-family: Inter, system-ui, sans-serif; font-size: 11px; font-weight: 600;
                box-shadow: 0 2px 8px rgba(15,23,42,0.18); max-width: 90%; text-align: center;">
    </div>
    """
    fmap.get_root().html.add_child(folium.Element(hint_html))
    folium.LayerControl(collapsed=True, position="topright").add_to(fmap)
    return fmap.get_root().render()
