import html
import folium
from branca.element import MacroElement, Template

from app.campuses import get_campus_config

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


class ClickPickerElement(MacroElement):
    """Injeta listener Leaflet no mapa Folium para selecao de coordenadas (RF-03)."""

    def __init__(self, map_var: str, initial_lat: float | None, initial_lng: float | None) -> None:
        super().__init__()
        initial_marker_js = ""
        if initial_lat is not None and initial_lng is not None:
            initial_marker_js = (
                f"pickerMarker = L.marker([{initial_lat}, {initial_lng}]).addTo(map);"
            )

        self._template = Template(
            f"""
            {{% macro script(this, kwargs) %}}
            (function() {{
                var map = {map_var};
                var pickerMarker = null;
                {initial_marker_js}
                map.getContainer().style.cursor = 'crosshair';
                map.on('click', function(e) {{
                    var lat = Number(e.latlng.lat.toFixed(6));
                    var lng = Number(e.latlng.lng.toFixed(6));
                    if (pickerMarker) {{
                        pickerMarker.setLatLng([lat, lng]);
                    }} else {{
                        pickerMarker = L.marker([lat, lng]).addTo(map);
                    }}
                    if (window.parent) {{
                        window.parent.postMessage({{
                            type: 'UFCG_CUIDA_PICK_LOCATION',
                            lat: lat,
                            lng: lng
                        }}, '*');
                    }}
                }});
            }})();
            {{% endmacro %}}
            """
        )


def build_reports_map(campus_code: str | None,
                      reports: list[dict],
                      focus_lat: float | None = None,
                      focus_lng: float | None = None,
                      focus_zoom: float | None = None) -> str:
    campus = get_campus_config(campus_code)

    has_focus = focus_lat is not None and focus_lng is not None
    center_lat = focus_lat if has_focus else campus.latitude
    center_lng = focus_lng if has_focus else campus.longitude
    zoom = focus_zoom if has_focus and focus_zoom is not None else (
        19 if has_focus else campus.zoom
    )

    fmap = folium.Map(
        location=[center_lat,center_lng],
        zoom_start=zoom,
        tiles="OpenStreetMap",
        control_scale=True,
    )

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
            tooltip=f"{title} ({status_label})",
            popup=folium.Popup(popup_html, max_width=280),
            icon=folium.Icon(color=icon_color, icon="exclamation-sign"),
        ).add_to(fmap)

    if has_focus:
        folium.CircleMarker(
            location=[focus_lat, focus_lng],
            radius=18,
            color="#F97316",
            weight=4,
            fill=True,
            fill_color="#F97316",
            fill_opacity=0.25,
            tooltip="Ocorrência selecionada"
        ).add_to(fmap) 
        
    legend_html = """
    <div style="position: fixed; bottom: 16px; left: 16px; z-index: 9999; background: rgba(255,255,255,0.94);
                border: 1px solid #CBD5E1; border-radius: 8px; padding: 8px 10px;
                font-family: Inter, system-ui, sans-serif; font-size: 11px; color: #0F172A;
                box-shadow: 0 2px 8px rgba(15,23,42,0.12);">
        <div style="font-weight:700; margin-bottom:4px;">Situação</div>
        <div><span style="color:#2563EB;">●</span> Recebido</div>
        <div><span style="color:#D97706;">●</span> Em análise</div>
        <div><span style="color:#7C3AED;">●</span> Encaminhado</div>
        <div><span style="color:#16A34A;">●</span> Resolvido</div>
        <div><span style="color:#DC2626;">●</span> Rejeitado</div>
    </div>
    """
    fmap.get_root().html.add_child(folium.Element(legend_html))
    return fmap.get_root().render()


def build_picker_map(campus_code: str | None, selected_lat: float | None, selected_lng: float | None) -> str:
    campus = get_campus_config(campus_code)
    center_lat = selected_lat if selected_lat is not None else campus.latitude
    center_lng = selected_lng if selected_lng is not None else campus.longitude

    fmap = folium.Map(
        location=[center_lat, center_lng],
        zoom_start=campus.zoom,
        tiles="OpenStreetMap",
        control_scale=True,
    )
    fmap.add_child(ClickPickerElement(fmap.get_name(), selected_lat, selected_lng))

    hint_html = """
    <div style="position: fixed; top: 12px; left: 50%; transform: translateX(-50%); z-index: 9999;
                background: rgba(11,59,117,0.92); color: #fff; border-radius: 999px; padding: 6px 14px;
                font-family: Inter, system-ui, sans-serif; font-size: 12px; font-weight: 600;
                box-shadow: 0 2px 8px rgba(15,23,42,0.2);">
        Toque ou clique no ponto exato do problema no campus
    </div>
    """
    fmap.get_root().html.add_child(folium.Element(hint_html))
    return fmap.get_root().render()
