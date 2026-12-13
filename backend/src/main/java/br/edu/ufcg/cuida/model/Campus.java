package br.edu.ufcg.cuida.model;

import java.util.List;

/**
 * Campi da UFCG com suas coordenadas geograficas centrais e poligonos de perimetro.
 */
public enum Campus {
    CAMPINA_GRANDE("Campina Grande (Sede)", -7.214243, -35.907747, 16, List.of(
            new GeoPoint(-7.216545, -35.912719),
            new GeoPoint(-7.216851, -35.912555),
            new GeoPoint(-7.216944, -35.912282),
            new GeoPoint(-7.217293, -35.909457),
            new GeoPoint(-7.216239, -35.905796),
            new GeoPoint(-7.212072, -35.905777),
            new GeoPoint(-7.211667, -35.905913),
            new GeoPoint(-7.211324, -35.906354),
            new GeoPoint(-7.211200, -35.907666),
            new GeoPoint(-7.212072, -35.909151),
            new GeoPoint(-7.214105, -35.909616),
            new GeoPoint(-7.214829, -35.910345),
            new GeoPoint(-7.215834, -35.912271),
            new GeoPoint(-7.216545, -35.912719)
    )),
    CAMPINA_GRANDE_CCBS("Campina Grande (CCBS)", -7.211320, -35.918980, 17, List.of(
            new GeoPoint(-7.210597, -35.919943),
            new GeoPoint(-7.211453, -35.920268),
            new GeoPoint(-7.211559, -35.919810),
            new GeoPoint(-7.211691, -35.919240),
            new GeoPoint(-7.211791, -35.918807),
            new GeoPoint(-7.211859, -35.918621),
            new GeoPoint(-7.212001, -35.918199),
            new GeoPoint(-7.211134, -35.917701),
            new GeoPoint(-7.210816, -35.919021),
            new GeoPoint(-7.210597, -35.919943)
    )),
    CAJAZEIRAS("Cajazeiras", -6.872446, -38.557207, 16, List.of(
            new GeoPoint(-6.872851, -38.559674),
            new GeoPoint(-6.873555, -38.558550),
            new GeoPoint(-6.874519, -38.558769),
            new GeoPoint(-6.875256, -38.558227),
            new GeoPoint(-6.872042, -38.554381),
            new GeoPoint(-6.869840, -38.554078),
            new GeoPoint(-6.869571, -38.557315),
            new GeoPoint(-6.871481, -38.559192),
            new GeoPoint(-6.872851, -38.559674)
    )),
    SOUSA("Sousa (BR-230)", -6.784729, -38.259304, 16, List.of(
            new GeoPoint(-6.781785, -38.262641),
            new GeoPoint(-6.787731, -38.262589),
            new GeoPoint(-6.787674, -38.255967),
            new GeoPoint(-6.781728, -38.256019),
            new GeoPoint(-6.781785, -38.262641)
    )),
    SOUSA_CENTRO("Sousa (Centro)", -6.762716, -38.228152, 18, List.of(
            new GeoPoint(-6.762835, -38.228507),
            new GeoPoint(-6.763229, -38.228491),
            new GeoPoint(-6.763185, -38.227931),
            new GeoPoint(-6.762340, -38.227965),
            new GeoPoint(-6.762332, -38.227794),
            new GeoPoint(-6.762200, -38.227798),
            new GeoPoint(-6.762225, -38.228476),
            new GeoPoint(-6.762835, -38.228507)
    )),
    PATOS("Patos", -7.059168, -37.274463, 17, List.of(
            new GeoPoint(-7.058731, -37.277225),
            new GeoPoint(-7.059045, -37.276582),
            new GeoPoint(-7.059650, -37.276264),
            new GeoPoint(-7.059781, -37.275188),
            new GeoPoint(-7.060292, -37.275238),
            new GeoPoint(-7.060481, -37.274983),
            new GeoPoint(-7.060449, -37.274213),
            new GeoPoint(-7.060746, -37.272585),
            new GeoPoint(-7.059945, -37.272471),
            new GeoPoint(-7.059904, -37.272746),
            new GeoPoint(-7.059439, -37.272677),
            new GeoPoint(-7.059473, -37.272447),
            new GeoPoint(-7.058381, -37.272341),
            new GeoPoint(-7.057480, -37.275483),
            new GeoPoint(-7.057987, -37.275933),
            new GeoPoint(-7.057609, -37.276681),
            new GeoPoint(-7.058731, -37.277225)
    )),
    CUITE("Cuité", -6.494735, -36.159079, 17, List.of(
            new GeoPoint(-6.495448, -36.161574),
            new GeoPoint(-6.496126, -36.159986),
            new GeoPoint(-6.496484, -36.157519),
            new GeoPoint(-6.494189, -36.157401),
            new GeoPoint(-6.493951, -36.157335),
            new GeoPoint(-6.493649, -36.156789),
            new GeoPoint(-6.492834, -36.156607),
            new GeoPoint(-6.494054, -36.158943),
            new GeoPoint(-6.494559, -36.160446),
            new GeoPoint(-6.495448, -36.161574)
    )),
    SUME("Sumé", -7.662023, -36.893078, 16, List.of(
            new GeoPoint(-7.661452, -36.895699),
            new GeoPoint(-7.663483, -36.893640),
            new GeoPoint(-7.665506, -36.892165),
            new GeoPoint(-7.665191, -36.890642),
            new GeoPoint(-7.660387, -36.891245),
            new GeoPoint(-7.659924, -36.891567),
            new GeoPoint(-7.658249, -36.893834),
            new GeoPoint(-7.658416, -36.894318),
            new GeoPoint(-7.659661, -36.895540),
            new GeoPoint(-7.661452, -36.895699)
    )),
    POMBAL("Pombal", -6.784693, -37.802526, 16, List.of(
            new GeoPoint(-6.787359, -37.804679),
            new GeoPoint(-6.787780, -37.803864),
            new GeoPoint(-6.787276, -37.801879),
            new GeoPoint(-6.785617, -37.802652),
            new GeoPoint(-6.785068, -37.802727),
            new GeoPoint(-6.784978, -37.800447),
            new GeoPoint(-6.784408, -37.800887),
            new GeoPoint(-6.783702, -37.801063),
            new GeoPoint(-6.783507, -37.800297),
            new GeoPoint(-6.781741, -37.801766),
            new GeoPoint(-6.781888, -37.801960),
            new GeoPoint(-6.781739, -37.802163),
            new GeoPoint(-6.782053, -37.802721),
            new GeoPoint(-6.782985, -37.802255),
            new GeoPoint(-6.783662, -37.803472),
            new GeoPoint(-6.784056, -37.803456),
            new GeoPoint(-6.784109, -37.804320),
            new GeoPoint(-6.787359, -37.804679)
    ));

    private final String label;
    private final double latitude;
    private final double longitude;
    private final int defaultZoom;
    private final List<GeoPoint> boundary;

    Campus(final String label, final double latitude, final double longitude,
            final int defaultZoom, final List<GeoPoint> boundary) {
        this.label = label;
        this.latitude = latitude;
        this.longitude = longitude;
        this.defaultZoom = defaultZoom;
        this.boundary = List.copyOf(boundary);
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

    public List<GeoPoint> getBoundary() {
        return boundary;
    }
}
