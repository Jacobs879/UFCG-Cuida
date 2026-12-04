package br.edu.ufcg.cuida.model;

/**
 * Campi da UFCG com suas coordenadas geograficas centrais.
 */
public enum Campus {
    CAMPINA_GRANDE("Campina Grande (Sede)", -7.2145, -35.9088, 16),
    CAJAZEIRAS("Cajazeiras", -6.8902, -38.5561, 16),
    SOUSA("Sousa", -6.7623, -38.2292, 16),
    PATOS("Patos", -7.0642, -37.2756, 16),
    CUITE("Cuité", -6.4847, -36.1536, 16),
    SUME("Sumé", -7.6742, -36.8856, 16),
    POMBAL("Pombal", -6.7745, -37.7988, 16);

    private final String label;
    private final double latitude;
    private final double longitude;
    private final int defaultZoom;

    Campus(final String label, final double latitude, final double longitude, final int defaultZoom) {
        this.label = label;
        this.latitude = latitude;
        this.longitude = longitude;
        this.defaultZoom = defaultZoom;
    }

    public String getLabel() {
        return label;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public int getDefaultZoom() {
        return defaultZoom;
    }
}
